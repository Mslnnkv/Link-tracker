package backend.academy.linktracker.scrapper.integrationTest;

import backend.academy.linktracker.scrapper.repository.orm.OrmTrackedLinkRepository;
import backend.academy.linktracker.scrapper.service.orm.OrmLinkService;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "app.access-type=ORM")
class OrmLinkServiceIntegrationTest extends AbstractLinkServiceIntegrationTest {

    @Override
    protected Class<?> expectedLinkServiceClass() {
        return OrmLinkService.class;
    }

    @Override
    protected Class<?> expectedTrackedLinkRepositoryClass() {
        return OrmTrackedLinkRepository.class;
    }
}
