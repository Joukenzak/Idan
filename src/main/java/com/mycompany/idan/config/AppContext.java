package com.mycompany.idan.config;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.mycompany.idan.dao.AkunDao;
import com.mycompany.idan.dao.PesananDao;

public final class AppContext {

    private static AnnotationConfigApplicationContext context;

    private AppContext() {
    }

    private static synchronized AnnotationConfigApplicationContext ctx() {
        if (context == null) {
            context = new AnnotationConfigApplicationContext(SpringConfig.class);
        }
        return context;
    }

    public static AkunDao akunDao() {
        return ctx().getBean(AkunDao.class);
    }

    public static PesananDao pesananDao() {
        return ctx().getBean(PesananDao.class);
    }

    public static synchronized void shutdown() {
        if (context != null) {
            context.close();
            context = null;
        }
    }
}
