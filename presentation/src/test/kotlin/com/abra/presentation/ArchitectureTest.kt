package com.abra.presentation

import androidx.lifecycle.ViewModel
import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import dagger.hilt.android.lifecycle.HiltViewModel
import org.junit.Test

class ArchitectureTest {
    private val importedClasses: JavaClasses =
        ClassFileImporter().importPackages("com.abra.presentation")

    @Test
    fun presentationDoesNotDependOnDataLayer() {
        noClasses()
            .that()
            .resideInAPackage("com.abra.presentation..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("com.abra.data..")
            .check(importedClasses)
    }

    @Test
    fun viewModelsAreAnnotatedWithHiltViewModel() {
        classes()
            .that()
            .haveSimpleNameEndingWith("ViewModel")
            .and()
            .resideInAPackage("com.abra.presentation..")
            .should()
            .beAnnotatedWith(HiltViewModel::class.java)
            .check(importedClasses)
    }

    @Test
    fun viewModelsExtendAndroidViewModel() {
        classes()
            .that()
            .haveSimpleNameEndingWith("ViewModel")
            .and()
            .resideInAPackage("com.abra.presentation..")
            .should()
            .beAssignableTo(ViewModel::class.java)
            .check(importedClasses)
    }

    @Test
    fun presentationDoesNotUseAndroidLog() {
        noClasses()
            .that()
            .resideInAPackage("com.abra.presentation..")
            .should()
            .dependOnClassesThat()
            .haveFullyQualifiedName("android.util.Log")
            .check(importedClasses)
    }
}
