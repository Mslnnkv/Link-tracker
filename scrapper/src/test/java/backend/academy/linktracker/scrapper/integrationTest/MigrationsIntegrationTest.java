package backend.academy.linktracker.scrapper.integrationTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.scrapper.ScrapperApplication;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = ScrapperApplication.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
class MigrationsIntegrationTest extends AbstractIntegrationTest {

    @Test
    void applicationStartsWithCleanDatabaseAndAppliesMigrations() {
        List<String> tableNames = jdbcTemplate.query("""
                SELECT table_name
                FROM information_schema.tables
                WHERE table_schema = 'public'
                ORDER BY table_name
                """, (rs, rowNum) -> rs.getString("table_name"));

        assertTrue(tableNames.contains("chats"));
        assertTrue(tableNames.contains("links"));
        assertTrue(tableNames.contains("chats_links"));
        assertTrue(tableNames.contains("chat_link_tags"));
        assertTrue(tableNames.contains("databasechangelog"));
        assertTrue(tableNames.contains("databasechangeloglock"));

        Long appliedChangesets = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM databasechangelog", Long.class);
        assertEquals(4L, appliedChangesets);
    }
}
