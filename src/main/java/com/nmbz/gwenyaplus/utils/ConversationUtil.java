package com.nmbz.gwenyaplus.utils;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:41 AM
 */
import com.nmbz.gwenyaplus.service.OperationMapperService;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.ApplicationContext;

public class ConversationUtil {
    public static OperationMapperService process(ApplicationContext applicationContext, String handlerClassName) throws Exception {
        OperationMapperService menuHandler;
        Class<? extends OperationMapperService> handlerClass = (Class)Class.forName(handlerClassName);
        try {
            menuHandler = (OperationMapperService)applicationContext.getBean(handlerClass);
        } catch (NoSuchBeanDefinitionException ex) {
            menuHandler = handlerClass.newInstance();
            applicationContext.getAutowireCapableBeanFactory().autowireBean(menuHandler);
        }
        return menuHandler;
    }
}

