import com.example.myproject.DemoApplication;
import com.example.myproject.mapper.ticket.ChangeMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * @author zhouxy
 * @date 2025年05月20日 10:10
 */
@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = DemoApplication.class)
public class DBTest {
    @Autowired
    private ChangeMapper changeMapper;

    @Test
    public void test() {
        changeMapper.selectAll();
    }
}
