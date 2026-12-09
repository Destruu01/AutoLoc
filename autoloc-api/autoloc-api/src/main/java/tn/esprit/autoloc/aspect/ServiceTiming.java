package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Aspect
@Component
public class ServiceTiming {

    private final Logger logger = Logger.getLogger(getClass().getName());

    @Around("execution(public * tn.esprit.autoloc.service..*.*(..))")
    public Object mesurer(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            long dureeMs = (System.nanoTime() - debut) / 1_000_000;
            logger.info(() -> joinPoint.getSignature().toShortString()
                    + " exécuté en " + dureeMs + " ms");
        }
    }
}