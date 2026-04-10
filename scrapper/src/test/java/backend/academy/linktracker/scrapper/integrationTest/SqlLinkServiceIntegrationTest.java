package backend.academy.linktracker.scrapper.integrationTest;

import backend.academy.linktracker.scrapper.repository.sql.SqlTrackedLinkRepository;
import backend.academy.linktracker.scrapper.service.sql.SqlLinkService;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "app.access-type=SQL")
class SqlLinkServiceIntegrationTest extends AbstractLinkServiceIntegrationTest {

    @Override
    protected Class<?> expectedLinkServiceClass() {
        return SqlLinkService.class;
    }

    @Override
    protected Class<?> expectedTrackedLinkRepositoryClass() {
        return SqlTrackedLinkRepository.class;
    }
}
