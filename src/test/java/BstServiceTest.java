import org.example.DTO.SearchResult;
import org.example.Entity.BstNode;
import org.example.Main;
import org.example.Repository.BstNodeRepository;
import org.example.Service.BtsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = Main.class)
public class BstServiceTest {



    @Autowired
    BstNodeRepository repository;

    @Autowired
    BtsService service;

    /*@Test
    void searchNodeShouldReturnNode() {

        BstNode node = new BstNode();
        node.setValue(50);

        when(repository.findByValue(50))
                .thenReturn(Optional.of(node));

        SearchResult result = service.serachNode(50);

        assertNotNull(result);
        assertEquals(true, result.found());
    }*/

    @Test
    void searchInsertedValue() {

        service.insert(50);

        SearchResult result = service.serachNode(50);

        assertTrue(result.found());
    }

    @Test
    void searchValueNotFound() {

        service.insert(50);

        SearchResult result = service.serachNode(99);

        assertFalse(result.found());
    }
}
