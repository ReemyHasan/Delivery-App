package com.employee.general.constants;

public class RouteConstants {

    public static final String API = "/api/v1";

    public static class MobileLog {
        public static final String ROOT = API + "/mobile-logs";
    }

    public static class EmployeeAuth {
        public static final String ROOT = API + "/employee/auth";
        public static final String LOGIN = ROOT + "/login";
        public static final String LOGOUT = ROOT + "/logout";
        public static final String UPDATE_FCM_TOKEN = ROOT + "/update-fcm-token";

        public static final String VERIFY_OTP = ROOT + "/verify-otp";
        public static final String RESEND_VERIFY_OTP = ROOT + "/resend-verification-otp";
        public static final String CHANGE_PASSWORD = ROOT + "/change-password";


        public static final String RESET_PASSWORD = ROOT + "/reset-password";
        public static final String SET_PREFERRED_LANGUAGE = ROOT + "/set-preferred-language";

        public static final String UPDATE_PROFILE_IMAGE = ROOT + "/update-profile-image";
        public static final String REFRESH_TOKEN = ROOT + "/refresh-token";
        public static final String GET_PROFILE = ROOT + "/my-profile";


        public static final String NOTIFICATION_PAGE = ROOT + "/my-notifications";
        public static final String MARK_NOTIFICATIONS_READ = ROOT + "/mark-notifications-read";
        public static final String CLEAR_NOTIFICATIONS = ROOT + "/clear-notifications";

    }

    public static class StaticData {
        public static final String ROOT = API + "/resources";
        public static final String GOVERNORATES = ROOT + "/governorates";
        public static final String CITIES = ROOT + "/cities";
        public static final String GOVERNORATE_CITIES = ROOT + "/governorates/{governorateId}/cities";

        public static final String ONBOARDING = ROOT + "/onboardings";
        public static final String PRIVACY_POLICY = ROOT + "/privacy-policy";
        public static final String TERMS_CONDITIONS = ROOT + "/terms-and-condition";


    }

    public static class Payment {
        public static final String ROOT = API + "/pricing";
        public static final String ACTIVE_PAYMENT_METHODS = ROOT + "/active-payment-methods";
    }

    public static class EmployeeVerifyClient {
        public static final String ROOT = API + "/employee/client";
        public static final String VERIFY = ROOT + "/{phoneNumber}/verify" ;
        public static final String VIEW_CLIENT = ROOT + "/{phoneNumber}";
        public static final String UPDATE_VERIFY = ROOT + "/{phoneNumber}/update-and-verify" ;


    }

    public static class EmployeePackage {
        public static final String ROOT = API + "/employee/packages";
        public static final String APPROVE_PACKAGE = ROOT + "/{packageId}/approve";
        public static final String UPDATE_PACKAGE = ROOT + "/{packageId}/update";

        public static final String GET_PACKAGE = ROOT + "/{packageId}";
        public static final String GET_TRACKING_PACKAGE = ROOT + "/tracking/{trackingNumber}";
        public static final String GET_PACKAGES = ROOT ;

        public static final String EMPLOYEE_APPROVE_CASH_PAYMENT = ROOT + "/{packageId}/approve-cash-payment";

        public static final String GET_AVAILABLE_PACKAGES_FOR_SHIPMENT = ROOT + "/ready-for-shipment";
        public static final String DELIVER_FINAL_CLIENT = ROOT + "/{trackingId}/final-delivery";

    }

    public static class EmployeeShipment {
        public static final String ROOT = API + "/employee/shipment";
        public static final String CREATE = ROOT ;
        public static final String SHIPMENT_ALLOWED_WAREHOUSES = ROOT + "/allowed-warehouses";
        public static final String GET_BY_PACKET_SHOP = ROOT + "/my-shipments";
        public static final String GET_BY_ID = ROOT + "/{shipmentId}";
        public static final String MY_ASSIGNED = ROOT + "/my-assigned";

        public static final String DISPATCH_PACKAGE = ROOT + "/{shipmentId}/dispatch-package/{trackingNumber}";
        public static final String IGNORE_PACKAGE = ROOT + "/{shipmentId}/ignore-package/{trackingNumber}";

        public static final String MARK_IN_TRANSIT = ROOT + "/{shipmentId}/mark-in-transit";
        public static final String MARK_IN_DELIVERED = ROOT + "/{shipmentId}/mark-in-delivered";

        public static final String CHECK_ARRIVAL_PACKAGE = ROOT + "/{shipmentId}/check-arrival/{trackingNumber}";


    }
}
