package org.example.checkin.config;

import org.springframework.aop.Advisor;
import org.springframework.aop.aspectj.AspectJExpressionPointcut;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.interceptor.*;

import java.util.Collections;

/**
 * 全局事务 AOP 配置
 * 作用：自动给 service 包下的所有类加上事务，无需在代码里写 @Transactional
 */
@Configuration
public class AopTransactionConfig {

    // 1. 定义切面范围：匹配 service 包下的所有类
    private static final String AOP_POINTCUT_EXPRESSION = "execution(* org.example.checkin.service.impl..*.*(..))";

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Bean
    public TransactionInterceptor txAdvice() {
        // 定义事务属性：
        // 1. 传播行为：REQUIRED (有事务就加入，没有就新建)
        // 2. 回滚规则：遇到任何 Exception 都回滚 (解决你之前 Checked Exception 不回滚的问题)
        RuleBasedTransactionAttribute txAttr = new RuleBasedTransactionAttribute();
        txAttr.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        txAttr.setIsolationLevel(TransactionDefinition.ISOLATION_DEFAULT);
        txAttr.setReadOnly(false);
        // 核心：回滚所有异常
        txAttr.setRollbackRules(Collections.singletonList(new RollbackRuleAttribute(Exception.class)));

        // 匹配所有方法
        NameMatchTransactionAttributeSource source = new NameMatchTransactionAttributeSource();
        source.addTransactionalMethod("*", txAttr); // "*" 代表所有方法名

        return new TransactionInterceptor(transactionManager, source);
    }

    @Bean
    public Advisor txAdviceAdvisor() {
        AspectJExpressionPointcut pointcut = new AspectJExpressionPointcut();
        pointcut.setExpression(AOP_POINTCUT_EXPRESSION);
        // 将事务拦截器应用到切点
        return new DefaultPointcutAdvisor(pointcut, txAdvice());
    }
}