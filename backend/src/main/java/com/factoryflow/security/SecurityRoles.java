package com.factoryflow.security;

/**
 * Centralised Spring Security role expression constants.
 * Use these in {@code @PreAuthorize} annotations instead of raw string literals
 * so that any rename of {@link com.factoryflow.identity.entity.enums.RoleName}
 * surfaces as a compile-time error here.
 */
public final class SecurityRoles {

    // Role name constants (must match RoleName enum values)
    public static final String BUYER_LOCAL     = "BUYER_LOCAL";
    public static final String BUYER_OVERSEAS  = "BUYER_OVERSEAS";
    public static final String MANAGER         = "MANAGER";
    public static final String OWNER           = "OWNER";
    public static final String WAREHOUSE       = "WAREHOUSE";
    public static final String DELIVERY        = "DELIVERY";

    // Composed @PreAuthorize expression strings
    public static final String IS_BUYER =
            "hasAnyRole('" + BUYER_LOCAL + "', '" + BUYER_OVERSEAS + "')";

    public static final String IS_STAFF =
            "hasAnyRole('" + MANAGER + "', '" + OWNER + "')";

    public static final String IS_WAREHOUSE_STAFF =
            "hasAnyRole('" + WAREHOUSE + "', '" + OWNER + "')";

    public static final String IS_DELIVERY_STAFF =
            "hasAnyRole('" + DELIVERY + "', '" + OWNER + "')";

    public static final String IS_FULFILLMENT_STAFF =
            "hasAnyRole('" + WAREHOUSE + "', '" + DELIVERY + "', '" + MANAGER + "', '" + OWNER + "')";

    private SecurityRoles() {}
}
