import cyberphone.com.account.entity.Role;
import cyberphone.com.account.entity.UserRole;
import cyberphone.com.account.repository.UserRoleRepository;
import cyberphone.com.account.service.S2RequestAccess;
import cyberphone.com.security.crypto.JwtRegisteredClaimsPolicy;
import cyberphone.com.security.decision.AccessSessionGuardPolicy;
import cyberphone.com.security.integration.AccessRequestGate;
import java.lang.reflect.Proxy;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Offline JVM probe with stub frameworks; does NOT test real SQL/Nimbus/Spring Security. */
public class S2SecurityBoundaryProbe {
    static int checks=0;
    static void yes(boolean v){checks++;if(!v)throw new AssertionError("check "+checks);}
    static void forbidden(Runnable work){checks++;try{work.run();throw new AssertionError("expected rejection");}catch(org.springframework.web.server.ResponseStatusException expected){}}
    @SuppressWarnings("unchecked")
    static UserRoleRepository roleRepo(String code) throws Exception {
        var ctor=Role.class.getDeclaredConstructor();ctor.setAccessible(true);Role role=ctor.newInstance();role.setCode(code);role.setId(1L);
        UserRole grant=UserRole.create(42L,1L,null,java.time.LocalDateTime.now());
        var field=UserRole.class.getDeclaredField("roleIdRef");field.setAccessible(true);field.set(grant,role);
        return (UserRoleRepository)Proxy.newProxyInstance(UserRoleRepository.class.getClassLoader(),new Class[]{UserRoleRepository.class},
            (proxy,method,args)->{if(method.getName().equals("findAllByUserId"))return List.of(grant);throw new UnsupportedOperationException(method.getName());});
    }
    public static void main(String[]args)throws Exception{
        Instant now=Instant.now();UUID sid=UUID.randomUUID();
        JwtRegisteredClaimsPolicy.ParsedClaims claims=new JwtRegisteredClaimsPolicy.ParsedClaims("access",42L,sid,"random-jti","local-issuer","local-audience",now.minusSeconds(5),now.plusSeconds(600),0,null);
        AccessRequestGate gate=new AccessRequestGate((jwt,clock)->Optional.of(claims),
            (verifiedSid,userId)->new AccessSessionGuardPolicy.GuardSnapshot(sid,42L,now.plusSeconds(1000),false,true,0),
            "local-issuer","local-audience");
        S2RequestAccess access=new S2RequestAccess(gate,roleRepo("ADMIN"));
        yes(access.self("Bearer abc.def.ghi")==42L);
        yes(access.require("Bearer abc.def.ghi","ADMIN")==42L);
        forbidden(()->access.require("Bearer abc.def.ghi","WAREHOUSE"));
        forbidden(()->access.self(null));
        forbidden(()->access.self(""));
        forbidden(()->access.self("Bearer"));
        forbidden(()->access.self("Bearer a.b.c extra"));
        forbidden(()->access.self("Basic abc.def.ghi"));
        forbidden(()->access.self("Bearer token.with.dots.here"));
        S2RequestAccess customer=new S2RequestAccess(gate,roleRepo("CUSTOMER"));
        yes(customer.require("Bearer abc.def.ghi","CUSTOMER")==42L);
        forbidden(()->customer.require("Bearer abc.def.ghi","ADMIN"));
        AccessRequestGate revoked=new AccessRequestGate((jwt,clock)->Optional.of(claims),
            (verifiedSid,userId)->new AccessSessionGuardPolicy.GuardSnapshot(sid,42L,now.plusSeconds(1000),true,true,0),"local-issuer","local-audience");
        S2RequestAccess revokedAccess=new S2RequestAccess(revoked,roleRepo("ADMIN"));
        forbidden(()->revokedAccess.self("Bearer abc.def.ghi"));
        AccessRequestGate stale=new AccessRequestGate((jwt,clock)->Optional.of(claims),
            (verifiedSid,userId)->new AccessSessionGuardPolicy.GuardSnapshot(sid,42L,now.plusSeconds(1000),false,true,1),"local-issuer","local-audience");
        S2RequestAccess staleAccess=new S2RequestAccess(stale,roleRepo("ADMIN"));
        forbidden(()->staleAccess.self("Bearer abc.def.ghi"));
        AccessRequestGate invalid=new AccessRequestGate((jwt,clock)->Optional.empty(),
            (verifiedSid,userId)->{throw new AssertionError("Must not query DB when JWT rejected");},"local-issuer","local-audience");
        S2RequestAccess invalidAccess=new S2RequestAccess(invalid,roleRepo("ADMIN"));
        forbidden(()->invalidAccess.self("Bearer abc.def.ghi"));
        yes(AccessSessionGuardPolicy.decide(new AccessSessionGuardPolicy.VerifiedAccess(sid,42L,0),
            new AccessSessionGuardPolicy.GuardSnapshot(sid,42L,now.minusSeconds(1),false,true,0),now)==AccessSessionGuardPolicy.Outcome.DENY_401);
        System.out.println("S2_SECURITY_OFFLINE_ASSERTIONS="+checks+" PASS");
    }
}
