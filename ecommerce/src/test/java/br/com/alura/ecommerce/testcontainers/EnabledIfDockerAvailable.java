package br.com.alura.ecommerce.testcontainers;

import org.junit.jupiter.api.extension.ExtendWith;
import org.testcontainers.DockerClientFactory;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotação JUnit 5 que faz o teste ser pulado (disabled) automaticamente
 * quando o Docker não está disponível (desligado ou não instalado).
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.TYPE, ElementType.METHOD })
@ExtendWith(EnabledIfDockerAvailable.DockerAvailableCondition.class)
public @interface EnabledIfDockerAvailable {

    String reason() default "Docker não está disponível — teste de Testcontainers pulado.";

    class DockerAvailableCondition implements org.junit.jupiter.api.extension.ExecutionCondition {

        @Override
        public org.junit.jupiter.api.extension.ConditionEvaluationResult evaluateExecutionCondition(
                org.junit.jupiter.api.extension.ExtensionContext context) {

            boolean dockerDisponivel;
            try {
                dockerDisponivel = DockerClientFactory.instance().isDockerAvailable();
            } catch (Exception e) {
                dockerDisponivel = false;
            }

            if (dockerDisponivel) {
                return org.junit.jupiter.api.extension.ConditionEvaluationResult.enabled(
                        "Docker disponível — Testcontainers podem ser executados.");
            }

            return org.junit.jupiter.api.extension.ConditionEvaluationResult.disabled(
                    "Docker nao esta disponivel - teste de Testcontainers pulado.");
        }
    }
}