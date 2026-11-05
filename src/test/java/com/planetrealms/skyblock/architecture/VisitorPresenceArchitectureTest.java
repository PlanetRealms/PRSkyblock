package com.planetrealms.skyblock.architecture;

import com.planetrealms.skyblock.planet.data.PlanetData;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.bukkit.entity.Player;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * A visitor must be registered when entering a planet even when they are not
 * eligible for an action bar (or when the action bar implementation changes).
 */
@AnalyzeClasses(packages = "com.planetrealms.skyblock")
public class VisitorPresenceArchitectureTest {
    @ArchTest
    static final ArchRule planetDataListenerRecordsWorldArrivals = classes()
            .that().haveSimpleName("PlanetDataListener")
            .should().callMethod(PlanetData.class, "addPlayerToWorld", Player.class);

    @ArchTest
    static final ArchRule actionBarListenerDoesNotOwnVisitorPresence = noClasses()
            .that().haveSimpleName("PlanetPlayerVisitorActionBarListener")
            .should().callMethod(PlanetData.class, "addPlayerToWorld", Player.class);
}
