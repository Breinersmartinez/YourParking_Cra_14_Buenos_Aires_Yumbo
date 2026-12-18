package com.example.parking_management.cuenta;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

// RNF-23: el dominio de cuenta es Java puro. Lo que importe de más (Spring, JPA, Jackson, Lombok) lo delata esta prueba.
@AnalyzeClasses(packages = "com.example.parking_management.cuenta", importOptions = ImportOption.DoNotIncludeTests.class)
class DominioSinFrameworksTest {

    @ArchTest
    static final ArchRule elDominioSoloUsaJavaYSuPropioPaquete = classes()
            .that().resideInAPackage("..cuenta.dominio..")
            .should().onlyDependOnClassesThat().resideInAnyPackage("java..", "..cuenta.dominio..");
}
