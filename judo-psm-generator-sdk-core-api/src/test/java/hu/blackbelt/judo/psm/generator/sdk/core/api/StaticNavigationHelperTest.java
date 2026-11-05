package hu.blackbelt.judo.psm.generator.sdk.core.api;

/*-
 * #%L
 * JUDO PSM Generator SDK Core API
 * %%
 * Copyright (C) 2018 - 2026 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.psm.accesspoint.MappedActorType;
import hu.blackbelt.judo.meta.psm.data.EntityType;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.namespace.Package;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static hu.blackbelt.judo.meta.psm.accesspoint.util.builder.AccesspointBuilders.newMappedActorTypeBuilder;
import static hu.blackbelt.judo.meta.psm.data.util.builder.DataBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.psm.derived.util.builder.DerivedBuilders.newStaticNavigationBuilder;
import static hu.blackbelt.judo.meta.psm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.psm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.psm.service.util.builder.ServiceBuilders.newMappedTransferObjectTypeBuilder;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Zeta esm2psm emits the actor type and service transfer objects before the entity's default transfer object
 * (ETL the reverse); the choice must not depend on that order. rackinspect's SDK failed to compile when the actor
 * type (no Attribute/Mask/QueryCustomizer classes) was picked. See change: split-etl-artifacts.
 */
class StaticNavigationHelperTest {

    private final EntityType user = newEntityTypeBuilder().withName("User").build();
    private final StaticNavigation navigation = newStaticNavigationBuilder().withName("_users_range").withTarget(user).build();

    private MappedTransferObjectType to(String name) {
        return newMappedTransferObjectTypeBuilder().withName(name).withEntityType(user).build();
    }

    private MappedActorType actor() {
        return newMappedActorTypeBuilder().withName("GenericUser").withEntityType(user).build();
    }

    private static Package pkg(String name, Object... content) {
        Package p = newPackageBuilder().withName(name).build();
        for (Object c : content) {
            if (c instanceof Package) {
                p.getPackages().add((Package) c);
            } else {
                p.getElements().add((hu.blackbelt.judo.meta.psm.namespace.NamespaceElement) c);
            }
        }
        return p;
    }

    private void model(Package... packages) {
        List<Package> all = new ArrayList<>(List.of(pkg("entities", user)));
        all.addAll(List.of(packages));
        Model model = newModelBuilder().withName("m").withPackages(all).build();
        PsmModel.buildPsmModel().build().addContent(model);
    }

    @Test
    void entityDefaultTransferObjectWinsWhateverTheOrder() {
        MappedTransferObjectType serviceUser = to("User");
        MappedTransferObjectType defaultUser = to("User");
        model(
                pkg("services", actor(), navigation, pkg("user_service", serviceUser)),
                pkg("_default_transferobjecttypes", pkg("entities", defaultUser)));

        assertSame(defaultUser, StaticNavigationHelper.staticNavigationTargetTransferObjectType(navigation));
    }

    @Test
    void withoutDefaultPackageTheFirstNonActorTransferObjectIsUsed() {
        MappedTransferObjectType first = to("UserInfo");
        model(pkg("services", actor(), navigation, first, to("UserDetail")));

        assertSame(first, StaticNavigationHelper.staticNavigationTargetTransferObjectType(navigation));
    }

    @Test
    void actorTypeAloneIsNotATarget() {
        model(pkg("services", actor(), navigation));

        assertThrows(IllegalArgumentException.class,
                () -> StaticNavigationHelper.staticNavigationTargetTransferObjectType(navigation));
    }
}
