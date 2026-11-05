package com.planetrealms.skyblock.architecture;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Keep the application from bypassing the shared executor or treating incoming
 * message adapters as services. Transport ownership is checked during tests.
 */
@AnalyzeClasses(packages = "com.planetrealms.skyblock")
public class CommunicationArchitectureTest {
    @ArchTest
    static final ArchRule onlyGatewayMayForward = noClasses()
            .that().resideOutsideOfPackage("..skyblock.server.remote..")
            .should().callMethod(
                    "com.planetrealms.protocol.communication.BackendCommunicator",
                    "forward",
                    "java.lang.String",
                    "com.planetrealms.protocol.communication.ForwardRequest"
            );

    @ArchTest
    static final ArchRule onlyGatewayMayRequestProxy = noClasses()
            .that().resideOutsideOfPackage("..skyblock.server.remote..")
            .should().callMethod(
                    "com.planetrealms.protocol.communication.BackendCommunicator",
                    "requestProxy",
                    "com.planetrealms.protocol.communication.ProxyBoundRequest"
            );

    @ArchTest
    static final ArchRule requestHandlersAreNotApplicationServices = noClasses()
            .that().resideOutsideOfPackage("..listener..")
            .should().dependOnClassesThat().areAnnotatedWith("com.planetrealms.protocol.annotation.PRRequestListener");
}
