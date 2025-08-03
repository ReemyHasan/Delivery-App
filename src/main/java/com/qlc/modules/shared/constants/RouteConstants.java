package com.qlc.modules.shared.constants;

public class RouteConstants {

    public static final String API = "/api/v1";

    public static class CLientAuth {
        public static final String ROOT = API + "/client/auth";
        public static final String LOGIN = ROOT + "/login";
        public static final String LOGOUT = ROOT + "/logout";

        public static final String REGISTER = ROOT + "/register";
        public static final String VERIFY_OTP = ROOT + "/verify-otp";
        public static final String RESEND_VERIFY_OTP = ROOT + "/resend-verification-otp";
        public static final String CHANGE_PASSWORD = ROOT + "/change-password";


        public static final String REQUEST_RESET_PASSWORD = ROOT + "/request-reset-password";
        public static final String VERIFY_RESET_PASSWORD = ROOT + "/verify-reset-code";
        public static final String RESET_PASSWORD = ROOT + "/reset-password";


    }

    public static class StaticData {
        public static final String ROOT = API + "/resources";
        public static final String COUNTRY = ROOT + "/governorates";
        public static final String CITY = ROOT + "/cities";

    }

}
