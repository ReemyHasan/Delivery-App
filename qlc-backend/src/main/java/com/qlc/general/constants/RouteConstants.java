package com.qlc.general.constants;

public class RouteConstants {

    public static final String API = "/api/v1";

    public static class MobileLog {
        public static final String ROOT = API + "/mobile-logs";
    }
    public static class CLientAuth {
        public static final String ROOT = API + "/client/auth";
        public static final String LOGIN = ROOT + "/login";
        public static final String LOGOUT = ROOT + "/logout";
        public static final String UPDATE_FCM_TOKEN = ROOT + "/update-fcm-token";

        public static final String REGISTER = ROOT + "/register";
        public static final String VERIFY_OTP = ROOT + "/verify-otp";
        public static final String RESEND_VERIFY_OTP = ROOT + "/resend-verification-otp";
        public static final String CHANGE_PASSWORD = ROOT + "/change-password";


        public static final String RESET_PASSWORD = ROOT + "/reset-password";
        public static final String COMPLETE_PROFILE = ROOT + "/complete-profile";
        public static final String SET_PREFERRED_LANGUAGE = ROOT + "/set-preferred-language";

        public static final String UPDATE_PROFILE = ROOT + "/update-profile";
        public static final String GET_PROFILE = ROOT + "/my-profile";
        public static final String NOTIFICATION_PAGE = ROOT + "/my-notifications";
//        public static final String NOTIFICATION_DETAILS = ROOT + "/my-notification/{group}";
        public static final String MARK_NOTIFICATIONS_READ = ROOT + "/mark-notifications-read";
        public static final String CLEAR_NOTIFICATIONS = ROOT + "/clear-notifications";

        public static final String DELETE_ACCOUNT = ROOT + "/delete-account";
        public static final String UPDATE_PROFILE_IMAGE = ROOT + "/update-profile-image";
        public static final String GET_NOTIFICATION_PREFERENCES = ROOT + "/notifications-sittings";
        public static final String TOGGLE_NOTIFICATION_PREFERENCE = ROOT + "/toggle-notification";
        public static final String TOGGLE_ALL_NOTIFICATION_PREFERENCE = ROOT + "/toggle-all-notification";

        public static final String REFRESH_TOKEN = ROOT + "/refresh-token";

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

    public static class ClientPackage {
        public static final String ROOT = API + "/client/packages";
        public static final String CREATE = ROOT ;
        public static final String SIMULATE = ROOT + "/simulate";
        public static final String CHECK_PACKAGE_BILL = ROOT + "/check-package-bill";
        public static final String DOWNLOAD_RECEIPT_BILL = ROOT + "/{packageId}/download-receipt-bill";

        public static final String VERIFY = ROOT + "/{packageId}/verify";
        public static final String RESEND_CODE = ROOT + "/{packageId}/resend-code";
        public static final String VIEW_PACKAGE = ROOT + "/{packageId}";
        public static final String TRACK_PACKAGE = ROOT + "/{packageId}/track";

        public static final String UPDATE = ROOT + "/{packageId}/update";
        public static final String SENT_PACKAGES = ROOT + "/sent-packages";
        public static final String RECEIVED_PACKAGES = ROOT + "/received-packages";
        public static final String ALL_PACKAGES = ROOT + "/all";

        public static final String PAY = ROOT + "/{packageId}/pay";
        public static final String GET_PRICE_PER_DOLLAR = ROOT + "/{packageId}/price-per-dollar";
        public static final String VIEW_PACKAGE_BY_TRACKING_ID = ROOT + "/tracking/{trackingId}";

        public static final String APPROVE_ARRIVAL = ROOT + "/{packageId}/approve-arrival";

    }

    public static class ClientWarehouse {
        public static final String ROOT = API + "/client/warehouses";
        public static final String WAREHOUSES = ROOT ;

    }
    public static class EmployeeWarehouse {
        public static final String ROOT = API + "/employee/warehouses";
        public static final String WAREHOUSES = ROOT ;

    }

    public static class EmployeePackage {
        public static final String ROOT = API + "/employee/packages";
        public static final String APPROVE_PACKAGE = ROOT + "/{packageId}/approve";
        public static final String UPDATE_PACKAGE = ROOT + "/{packageId}/update";
        public static final String CHANGE_LOCATION = ROOT + "/{packageId}/change-location";
        public static final String MARK_IN_TRANSIT = ROOT + "/{packageId}/mark-in-transit";
        public static final String UPDATE_STATUS = ROOT + "/{packageId}/update-status";

//        public static final String RECEIVE_PACKAGE_AT_LOCATION = ROOT + "/{packageId}/receive-at-location";
//        public static final String SEND_PACKAGE_TO_LOCATION = ROOT + "/{packageId}/send-to-location";
        public static final String GET_PACKAGE = ROOT + "/{packageId}";
        public static final String GET_TRACKING_PACKAGE = ROOT + "/tracking/{trackingNumber}";
        public static final String GET_PACKAGES = ROOT ;
        public static final String GET_HANDLED_PACKAGES = ROOT + "/handled";
        public static final String GET_UNHANDLED_PACKAGES = ROOT + "/unhandled";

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
