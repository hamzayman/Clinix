package hospital.security;
//fel security bshof eh el role el 3ando
//law hawlt a3ml haga gher el mtlob mno --> throw unauthorized exception
import java.util.EnumSet;
import java.util.Set;

public class AccountantRole implements Role {
    private static final Set<Permission> PERMISSIONS = EnumSet.of(
            Permission.GENERATE_INVOICE, Permission.RECORD_PAYMENT, Permission.VIEW_BILLING_REPORTS);

    @Override public String getName() { return "ACCOUNTANT"; }
    @Override public boolean can(Permission p) { return PERMISSIONS.contains(p); }
}
