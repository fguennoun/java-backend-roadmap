package com.roadmap.m17;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

import com.roadmap.m17.application.RegisterUser;
import com.roadmap.m17.adapter.UserController;
import com.roadmap.m17.domain.User;
import com.roadmap.m17.infrastructure.InMemoryUserRepository;

/** C200: demonstrates inbound adapter -> use case -> domain and outbound repository port. */
final class ArchitectureDemo {
    private static final Logger LOG = DemoLog.get(ArchitectureDemo.class);
    private ArchitectureDemo() {}
    static void run() {
        var repository = new InMemoryUserRepository();
        var useCase = new RegisterUser(repository);
        // The inbound adapter invokes the application boundary.
        User created = new UserController(useCase).postUser("Ada");
        LOG.info("C200 clean architecture: " + repository.findById(created.id()).orElseThrow());
    }
}
