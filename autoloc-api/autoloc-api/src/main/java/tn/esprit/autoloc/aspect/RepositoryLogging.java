package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Aspect
@Component
public class RepositoryLogging {

    private final Logger logger = Logger.getLogger(getClass().getName());

    @Pointcut("execution(public * tn.esprit.autoloc.repository..*.*(..))")
    public void repositoryMethods() {
        // Pointcut : méthodes publiques de la couche des dépôts
    }

    @Around("repositoryMethods()")
    public Object log(ProceedingJoinPoint joinPoint) throws Throwable {
        String classe = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methode = joinPoint.getSignature().getName();

        logger.info(() -> "Début : " + classe + "." + methode);
        try {
            return joinPoint.proceed();
        } finally {
            logger.info(() -> "Fin : " + classe + "." + methode);
        }
    }
}