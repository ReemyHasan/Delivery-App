package com.employee.general.constants;


public class Constants {

    /// //data pagination
    public static final int DEFAULT_PAGE_SIZE = 20;


    /// /// otp
    public static final String OTP_DEFAULT_EXPIRATION_MINUTES = "5";

    public static final int OTP_MAX_ATTEMPT = 6;
    public static final int OTP_REQUEST_MAX_ATTEMPT = 5;

    /// ////// blocking
    public static final int TEMP_BLOCK_MINUTES = 5;


    public static final int PERM_BLOCK_ATTEMPTS = 10;

    public static final int LOGIN_MAX_ATTEMPT = 10;

    public static final String SAVED_DAYS_DEVICE_FINGERPRINT = "180";

    public static final int ATTEMPT_EXPIRY = 15;



    /// / saving files
    public static final long MAX_FILE_SIZE_MB = 5;
    public static final long MAX_FILE_SIZE_BYTES = MAX_FILE_SIZE_MB * 1024 * 1024;

    public static final long MAX_NATIONAL_ID_FILE_SIZE_BYTES = 2 * 1024 * 1024;





}
