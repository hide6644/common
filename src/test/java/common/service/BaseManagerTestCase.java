package common.service;

import java.util.Map;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.MutablePropertyValues;
import org.springframework.beans.PropertyAccessorFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import common.webapp.util.ConvertUtil;
import lombok.extern.log4j.Log4j2;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(locations = { "classpath:/common/service/applicationContext-resources.xml",
        "classpath:/common/dao/applicationContext-dao.xml", "classpath:/applicationContext-service.xml",
        "classpath*:/**/applicationContext.xml"
})
@Transactional
@Rollback
@Log4j2
public abstract class BaseManagerTestCase {

    protected ResourceBundle rb;

    @Autowired
    protected ApplicationContext applicationContext;

    public BaseManagerTestCase() {
        String className = this.getClass().getName();

        try {
            rb = ResourceBundle.getBundle(className);
        } catch (MissingResourceException e) {
            log.trace("No resource bundle found for:{}", className, e);
        }
    }

    protected Object populate(Object obj) {
        Map<String, String> map = ConvertUtil.convertBundleToMap(rb);
        PropertyAccessorFactory.forBeanPropertyAccess(obj).setPropertyValues(new MutablePropertyValues(map), true, true);
        return obj;
    }
}
