package com.roadmap.m17;

import com.roadmap.m17.application.RegisterUser;
import com.roadmap.m17.domain.User;
import com.roadmap.m17.infrastructure.InMemoryUserRepository;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ArchitectureDemoTest {
    @Test void useCasePersistsThroughPort(){
        var repository=new InMemoryUserRepository();var useCase=new RegisterUser(repository);User user=useCase.execute("Ada");
        assertEquals("Ada",repository.findById(user.id()).orElseThrow().name());
        assertThrows(IllegalArgumentException.class,()->useCase.execute(" "));
    }
}
