package com.abra.domain

import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.junit.Test

class ArchitectureTest {
    private val importedClasses: JavaClasses =
        ClassFileImporter().importPackages("com.abra.domain")

    @Test
    fun domainDoesNotDependOnAndroid() {
        noClasses()
            .that()
            .resideInAPackage("com.abra.domain..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("android..", "androidx..")
            .check(importedClasses)
    }

    @Test
    fun domainDoesNotDependOnHilt() {
        noClasses()
            .that()
            .resideInAPackage("com.abra.domain..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("dagger.hilt..")
            .check(importedClasses)
    }

    @Test
    fun useCasesResideInDomain() {
        classes()
            .that()
            .haveSimpleNameEndingWith("UseCase")
            .and()
            .haveSimpleNameNotEndingWith("UseCases")
            .should()
            .resideInAPackage("com.abra.domain..")
            .check(importedClasses)
    }
}
