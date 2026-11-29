package br.com.alura.ecommerce.entity;

import br.com.alura.ecommerce.dto.RequisicaoProduto;
import br.com.alura.ecommerce.service.ProdutoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de reflexão que verificam se as anotações de nullability
 * estão aplicadas nos lugares esperados.
 *
 * <p><b>Detalhe técnico importante:</b> as anotações de nullability (sejam
 * do Spring {@code org.springframework.lang.Nullable} ou do JSpecify
 * {@code org.jspecify.annotations.Nullable}) usam
 * {@link java.lang.annotation.ElementType#TYPE_USE} como target. Por isso,
 * a reflexão precisa usar {@code getAnnotatedType()}.</p>
 *
 * <p>Para que os testes funcionem independentemente de qual API de
 * nullability está em uso (Spring ou JSpecify), a verificação é feita
 * pelo nome qualificado da anotação.</p>
 */
@DisplayName("Null Safety: Anotações de Nullability")
class NullSafetyAnotacoesTest {

    private static final String NULLABLE = "Nullable";
    private static final String NULL_MARKED = "NullMarked";
    private static final String NON_NULL_API = "NonNullApi";

    /**
     * Verifica se um conjunto de anotações contém uma com o nome especificado.
     */
    private static boolean contemNome(Annotation[] anotacoes, String nomeAnotacao) {
        for (Annotation a : anotacoes) {
            if (a.annotationType().getSimpleName().equals(nomeAnotacao)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Verifica a presença de uma anotação em um Field, considerando tanto
     * anotações de FIELD (Spring) quanto de TYPE_USE (JSpecify).
     */
    private static boolean temAnotacaoField(Field field, String nomeAnotacao) {
        // Spring @Nullable tem @Target({FIELD, METHOD, PARAMETER, TYPE_USE})
        // então pode estar presente diretamente no field
        if (contemNome(field.getAnnotations(), nomeAnotacao)) {
            return true;
        }
        // JSpecify @Nullable tem apenas @Target(TYPE_USE)
        // então só aparece no annotated type
        return contemNome(field.getAnnotatedType().getAnnotations(), nomeAnotacao);
    }

    /**
     * Verifica a presença de uma anotação no retorno de um Method.
     */
    private static boolean temAnotacaoRetorno(Method method, String nomeAnotacao) {
        // Spring: pode estar como METHOD
        if (contemNome(method.getAnnotations(), nomeAnotacao)) {
            return true;
        }
        // JSpecify: só como TYPE_USE no retorno
        return contemNome(method.getAnnotatedReturnType().getAnnotations(), nomeAnotacao);
    }

    /**
     * Verifica a presença de uma anotação em um parâmetro de AnnotatedType,
     * considerando que pode estar como TYPE_USE (JSpecify) ou como
     * PARAMETER (Spring).
     */
    private static boolean temAnotacaoParametro(AnnotatedType tipo, java.lang.reflect.Parameter parametro, String nomeAnotacao) {
        // Spring: pode estar como PARAMETER
        if (contemNome(parametro.getAnnotations(), nomeAnotacao)) {
            return true;
        }
        // JSpecify: só como TYPE_USE
        return contemNome(tipo.getAnnotations(), nomeAnotacao);
    }

    private static boolean temAnotacaoClasse(Class<?> classe, String... nomes) {
        for (String nome : nomes) {
            if (contemNome(classe.getAnnotations(), nome)) {
                return true;
            }
        }
        return false;
    }

    private static boolean temAnotacaoPackage(Package pkg, String... nomes) {
        if (pkg == null) {
            return false;
        }
        for (String nome : nomes) {
            if (contemNome(pkg.getAnnotations(), nome)) {
                return true;
            }
        }
        return false;
    }

    @Nested
    @DisplayName("Entidade Produto")
    class ProdutoNullSafetyTest {

        @Test
        @DisplayName("Campo 'descricao' deve ter @Nullable")
        void campoDescricaoDeveTerNullable() throws NoSuchFieldException {
            Field campo = Produto.class.getDeclaredField("descricao");

            assertThat(temAnotacaoField(campo, NULLABLE))
                    .as("descricao é um campo opcional e deve ter @Nullable")
                    .isTrue();
        }

        @Test
        @DisplayName("Campo 'nome' NÃO deve ter @Nullable")
        void campoNomeNaoDeveTerNullable() throws NoSuchFieldException {
            Field campo = Produto.class.getDeclaredField("nome");

            assertThat(temAnotacaoField(campo, NULLABLE))
                    .as("nome é um campo obrigatório e NÃO deve ter @Nullable")
                    .isFalse();
        }

        @Test
        @DisplayName("Getter getDescricao() deve ter @Nullable no retorno")
        void getterDescricaoDeveTerNullable() throws NoSuchMethodException {
            Method getter = Produto.class.getDeclaredMethod("getDescricao");

            assertThat(temAnotacaoRetorno(getter, NULLABLE))
                    .as("getDescricao() pode retornar null e deve ter @Nullable")
                    .isTrue();
        }

        @Test
        @DisplayName("Getter getNome() NÃO deve ter @Nullable no retorno")
        void getterNomeNaoDeveTerNullable() throws NoSuchMethodException {
            Method getter = Produto.class.getDeclaredMethod("getNome");

            assertThat(temAnotacaoRetorno(getter, NULLABLE))
                    .as("getNome() nunca retorna null e NÃO deve ter @Nullable")
                    .isFalse();
        }

        @Test
        @DisplayName("Construtor: segundo parâmetro (descricao) deve ter @Nullable")
        void construtorSegundoParametroDeveTerNullable() throws NoSuchMethodException {
            Constructor<Produto> construtor = Produto.class.getDeclaredConstructor(
                    String.class, String.class, java.math.BigDecimal.class);
            AnnotatedType tipoParametro = construtor.getAnnotatedParameterTypes()[1];
            java.lang.reflect.Parameter parametro = construtor.getParameters()[1];

            assertThat(temAnotacaoParametro(tipoParametro, parametro, NULLABLE))
                    .as("O segundo parâmetro do construtor (descricao) deve ter @Nullable")
                    .isTrue();
        }
    }

    @Nested
    @DisplayName("DTO RequisicaoProduto (record)")
    class RequisicaoProdutoNullSafetyTest {

        @Test
        @DisplayName("Componente 'descricao' deve ter @Nullable")
        void componenteDescricaoDeveTerNullable() {
            RecordComponent componente = encontrarComponente("descricao");
            AnnotatedType tipo = componente.getAnnotatedType();

            // Records: verificar tanto no annotated type quanto no accessor method
            boolean noTipo = contemNome(tipo.getAnnotations(), NULLABLE);
            boolean noAccessor = false;
            try {
                Method accessor = componente.getAccessor();
                noAccessor = temAnotacaoRetorno(accessor, NULLABLE);
            } catch (Exception ignored) {
            }

            assertThat(noTipo || noAccessor)
                    .as("descricao é um campo opcional do record e deve ter @Nullable")
                    .isTrue();
        }

        @Test
        @DisplayName("Componente 'nome' NÃO deve ter @Nullable")
        void componenteNomeNaoDeveTerNullable() {
            RecordComponent componente = encontrarComponente("nome");
            AnnotatedType tipo = componente.getAnnotatedType();

            boolean noTipo = contemNome(tipo.getAnnotations(), NULLABLE);
            boolean noAccessor = false;
            try {
                Method accessor = componente.getAccessor();
                noAccessor = temAnotacaoRetorno(accessor, NULLABLE);
            } catch (Exception ignored) {
            }

            assertThat(noTipo || noAccessor)
                    .as("nome é obrigatório (validado por @NotBlank) e NÃO deve ter @Nullable")
                    .isFalse();
        }

        private RecordComponent encontrarComponente(String nome) {
            RecordComponent[] componentes = RequisicaoProduto.class.getRecordComponents();
            for (RecordComponent rc : componentes) {
                if (rc.getName().equals(nome)) {
                    return rc;
                }
            }
            throw new IllegalArgumentException("Componente não encontrado: " + nome);
        }
    }

    @Nested
    @DisplayName("Service ProdutoService")
    class ProdutoServiceNullSafetyTest {

        @Test
        @DisplayName("Classe/package deve ter @NullMarked ou @NonNullApi")
        void classeOuPackageDeveTerNullMarkedOuNonNullApi() {
            // No Spring, @NonNullApi é aplicado no package (package-info.java)
            // No JSpecify, @NullMarked é aplicado na classe
            boolean naClasse = temAnotacaoClasse(ProdutoService.class, NULL_MARKED, NON_NULL_API);
            boolean noPackage = temAnotacaoPackage(ProdutoService.class.getPackage(), NULL_MARKED, NON_NULL_API);

            assertThat(naClasse || noPackage)
                    .as("ProdutoService deve ter @NullMarked (JSpecify na classe) ou @NonNullApi (Spring no package)")
                    .isTrue();
        }

        @Test
        @DisplayName("Parâmetro 'id' do buscarPorId NÃO deve ter @Nullable")
        void parametroIdNaoDeveTerNullable() throws NoSuchMethodException {
            Method metodo = ProdutoService.class.getDeclaredMethod("buscarPorId", Long.class);
            AnnotatedType tipoParametro = metodo.getAnnotatedParameterTypes()[0];
            java.lang.reflect.Parameter parametro = metodo.getParameters()[0];

            assertThat(temAnotacaoParametro(tipoParametro, parametro, NULLABLE))
                    .as("id não deve ter @Nullable porque a classe está marcada como non-null por padrão")
                    .isFalse();
        }
    }
}