package com.wiremit.transfers;

import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1)
public class SensitiveDataMigration implements ApplicationRunner {
    private final JdbcTemplate jdbcTemplate;
    private final SensitiveDataCrypto crypto;

    public SensitiveDataMigration(JdbcTemplate jdbcTemplate, SensitiveDataCrypto crypto) {
        this.jdbcTemplate = jdbcTemplate;
        this.crypto = crypto;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<NamedValue> customers = jdbcTemplate.query(
                "SELECT id, display_name FROM customers",
                (result, row) -> new NamedValue(result.getLong("id"),
                        result.getString("display_name")));
        customers.forEach(customer -> {
            String displayName = crypto.decrypt(customer.value());
            jdbcTemplate.update(
                    "UPDATE customers SET display_name = ? WHERE id = ?",
                    crypto.encrypt(displayName), customer.id());
        });

        List<RecipientValue> recipients = jdbcTemplate.query(
                "SELECT id, display_name, destination_ref FROM recipients",
                (result, row) -> new RecipientValue(
                        result.getLong("id"),
                        result.getString("display_name"),
                        result.getString("destination_ref")));
        recipients.forEach(recipient -> {
            String displayName = crypto.decrypt(recipient.displayName());
            String destinationRef = crypto.decrypt(recipient.destinationRef());
            jdbcTemplate.update(
                    "UPDATE recipients SET display_name = ?, destination_ref = ?, "
                            + "destination_ref_hash = ? WHERE id = ?",
                    crypto.encrypt(displayName),
                    crypto.encrypt(destinationRef),
                    crypto.destinationRefHash(destinationRef),
                    recipient.id());
        });

        jdbcTemplate.execute(
                "ALTER TABLE recipients ALTER COLUMN destination_ref_hash SET NOT NULL");
        jdbcTemplate.execute(
                "CREATE UNIQUE INDEX IF NOT EXISTS uq_recipient_customer_destination_hash "
                        + "ON recipients (customer_id, destination_ref_hash)");
    }

    private record NamedValue(long id, String value) {
    }

    private record RecipientValue(long id, String displayName, String destinationRef) {
    }
}
