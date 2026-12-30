package com.sprint.mopl.architecture;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.simpleNameEndingWith;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.querydsl.core.types.dsl.EntityPathBase;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 패키지 경계 규칙. 기준은 {@code docs/architecture.md}의 의존 방향이다.
 *
 * <ul>
 *   <li>모듈끼리는 상대 모듈의 {@code api} 패키지만 참조한다.</li>
 *   <li>{@code domain}은 {@code application}·{@code adapter}에 의존하지 않는다.</li>
 *   <li>{@code application}은 {@code adapter.web}·{@code adapter.listener}에 의존하지 않는다. 조회용 {@code adapter.infra}는 허용한다.</li>
 *   <li>{@code adapter.web}·{@code adapter.listener}는 {@code adapter.infra}에 직접 의존하지 않는다.</li>
 *   <li>{@code global}은 모듈에 의존하지 않는다.</li>
 *   <li>모듈 간 순환 의존을 금지한다.</li>
 * </ul>
 *
 * <p>읽기 전용 {@code ~QueryRepository}가 다른 모듈의 테이블을 조인하는 것은 허용한다. 모듈 경계와 순환 규칙에서 {@code ~QueryRepository}가
 * 다른 모듈의 QueryDSL Q클래스를 쓰는 것만 예외로 둔다.
 */
class ArchitectureTest {

    private static final String ROOT = "com.sprint.mopl";

    /** 조회용 조인 예외: 읽기 전용 {@code ~QueryRepository}는 다른 모듈의 Q클래스를 쓸 수 있다. */
    private static final DescribedPredicate<JavaClass> QUERY_REPOSITORY =
            resideInAPackage(ROOT + ".*.adapter.infra..").and(simpleNameEndingWith("QueryRepository"));

    private static final DescribedPredicate<JavaClass> QUERYDSL_ENTITY = assignableTo(EntityPathBase.class);

    private static JavaClasses importedClasses;

    @BeforeAll
    static void importClasses() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(ROOT);
    }

    @Test
    @DisplayName("모듈은 다른 모듈의 api 패키지 외에는 의존하지 않는다")
    void modulesDependOnlyOnOtherModulesApi() {
        slices().matching(ROOT + ".(*)..")
                .should()
                .notDependOnEachOther()
                .ignoreDependency(alwaysTrue(), resideInAnyPackage(ROOT + ".global..", ROOT + ".*.api.."))
                .ignoreDependency(QUERY_REPOSITORY, QUERYDSL_ENTITY)
                .allowEmptyShould(true)
                .check(importedClasses);
    }

    @Test
    @DisplayName("domain은 application·adapter에 의존하지 않는다")
    void domainIsIndependent() {
        noClasses()
                .that()
                .resideInAPackage(ROOT + ".*.domain..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(ROOT + ".*.application..", ROOT + ".*.adapter..")
                .allowEmptyShould(true)
                .check(importedClasses);
    }

    @Test
    @DisplayName("application은 adapter.web·adapter.listener에 의존하지 않는다")
    void applicationDoesNotDependOnInboundAdapter() {
        noClasses()
                .that()
                .resideInAPackage(ROOT + ".*.application..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(ROOT + ".*.adapter.web..", ROOT + ".*.adapter.listener..")
                .allowEmptyShould(true)
                .check(importedClasses);
    }

    @Test
    @DisplayName("adapter.web·adapter.listener는 adapter.infra에 직접 의존하지 않는다")
    void inboundAdapterDoesNotUseInfra() {
        noClasses()
                .that()
                .resideInAnyPackage(ROOT + ".*.adapter.web..", ROOT + ".*.adapter.listener..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage(ROOT + ".*.adapter.infra..")
                .allowEmptyShould(true)
                .check(importedClasses);
    }

    @Test
    @DisplayName("global은 모듈에 의존하지 않는다")
    void globalDoesNotDependOnModules() {
        noClasses()
                .that()
                .resideInAPackage(ROOT + ".global..")
                .should()
                .dependOnClassesThat(resideInAPackage(ROOT + "..").and(resideOutsideOfPackage(ROOT + ".global..")))
                .check(importedClasses);
    }

    @Test
    @DisplayName("모듈 간 순환 의존이 없다")
    void noCyclesBetweenModules() {
        slices().matching(ROOT + ".(*)..")
                .should()
                .beFreeOfCycles()
                .ignoreDependency(QUERY_REPOSITORY, QUERYDSL_ENTITY)
                .allowEmptyShould(true)
                .check(importedClasses);
    }
}
