package common.dao;

import java.util.Map;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.MutablePropertyValues;
import org.springframework.beans.PropertyAccessorFactory;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import common.webapp.util.ConvertUtil;
import lombok.extern.log4j.Log4j2;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(locations = { "classpath:/common/dao/applicationContext-resources.xml",
        "classpath:/common/dao/applicationContext-dao.xml", "classpath*:/applicationContext.xml" })
@Transactional
@Rollback
@Log4j2
public abstract class BaseDaoTestCase {

    public static final String PERSISTENCE_UNIT_NAME = "ApplicationEntityManager";

    protected ResourceBundle rb;

    @PersistenceContext(unitName = PERSISTENCE_UNIT_NAME)
    protected EntityManager entityManager;

    public BaseDaoTestCase() {
        String className = this.getClass().getName();

        try {
            rb = ResourceBundle.getBundle(className);
        } catch (MissingResourceException e) {
            log.trace("No resource bundle found for:{}", className, e);
        }
    }

    protected Object populate(final Object obj) {
        Map<String, String> map = ConvertUtil.convertBundleToMap(rb);
        PropertyAccessorFactory.forBeanPropertyAccess(obj).setPropertyValues(new MutablePropertyValues(map), true, true);
        return obj;
    }
}
