package common.service.impl;

import java.util.Map;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.MutablePropertyValues;
import org.springframework.beans.PropertyAccessorFactory;

import common.webapp.util.ConvertUtil;
import lombok.extern.log4j.Log4j2;

@ExtendWith(MockitoExtension.class)
@Log4j2
public abstract class BaseManagerMockTestCase {

    protected ResourceBundle rb;

    public BaseManagerMockTestCase() {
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
