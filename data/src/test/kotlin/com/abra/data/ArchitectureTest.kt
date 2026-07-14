package com.abra.data

import com.tngtech.archunit.core.domain.JavaClasses
import com.tngtech.archunit.core.importer.ClassFileImporter
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses
import org.junit.Test

class ArchitectureTest {
    private val importedClasses: JavaClasses =
        ClassFileImporter().importPackages("com.abra.data")

    @Test
    fun dataDoesNotUseAndroidLogOutsideLoggingPackage() {
        noClasses()
            .that()
            .resideInAPackage("com.abra.data..")
            .and()
            .resideOutsideOfPackage("com.abra.data.logging..")
            .should()
            .dependOnClassesThat()
            .haveFullyQualifiedName("android.util.Log")
            .check(importedClasses)
    }
}
