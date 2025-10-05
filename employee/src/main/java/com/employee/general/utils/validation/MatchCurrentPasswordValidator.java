package com.employee.general.utils.validation;


import com.employee.general.utils.validation.MatchCurrentPassword;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class MatchCurrentPasswordValidator  implements ConstraintValidator<MatchCurrentPassword, Object> {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String field;
    private String message;
    private String table;
    private String passwordField;

    @Override
    public void initialize(MatchCurrentPassword constraintAnnotation) {
        this.field = constraintAnnotation.field();
        this.table = constraintAnnotation.table();
        this.passwordField = constraintAnnotation.passwordField();

    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        Object fieldValue = new BeanWrapperImpl(value).getPropertyValue(field);

        if (fieldValue == null) {
            return false;
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        try {
            String sql = String.format("SELECT %s FROM %s WHERE %s = ?", passwordField, table, "phone_number");
            String storedPassword = jdbcTemplate.queryForObject(sql, new Object[]{username}, String.class);

            boolean matches = passwordEncoder.matches(fieldValue.toString(), storedPassword);

            if (!matches) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(message)
                        .addPropertyNode(field)
                        .addConstraintViolation();
            }

            return matches;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }
}