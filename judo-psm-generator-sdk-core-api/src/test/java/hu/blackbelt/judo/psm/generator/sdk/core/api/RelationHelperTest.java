package hu.blackbelt.judo.psm.generator.sdk.core.api;

import hu.blackbelt.judo.meta.psm.data.AssociationEnd;
import hu.blackbelt.judo.meta.psm.data.EntityType;
import hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static hu.blackbelt.judo.meta.psm.data.util.builder.DataBuilders.newAssociationEndBuilder;
import static hu.blackbelt.judo.meta.psm.data.util.builder.DataBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.psm.service.util.builder.ServiceBuilders.newMappedTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.psm.service.util.builder.ServiceBuilders.newTransferObjectRelationBuilder;
import static hu.blackbelt.judo.meta.psm.type.util.builder.TypeBuilders.newCardinalityBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * JNG-6542: which relations of the generated DAO have add and remove methods.
 */
class RelationHelperTest {

    @ParameterizedTest(name = "{0}..{1}: add {2}, remove {3}")
    @CsvSource({
            "0, 1, false, false",
            "1, 1, false, false",
            "0, -1, true, true",
            "2, -1, true, true",
            "0, 3, true, true",
            "2, 3, true, true",
            "3, 3, true, false" // below the lower bound the runtime refuses to remove
    })
    void addAndRemoveDependOnTheCardinality(int lower, int upper, boolean add, boolean remove) {
        final EntityType order = newEntityTypeBuilder().withName("Order").build();
        final AssociationEnd binding = newAssociationEndBuilder().withName("items").withTarget(order)
                .withCardinality(newCardinalityBuilder().withLower(lower).withUpper(upper).build()).build();
        final MappedTransferObjectType target = newMappedTransferObjectTypeBuilder().withName("Item").withEntityType(order).build();
        final TransferObjectRelation relation = newTransferObjectRelationBuilder().withName("items").withTarget(target).withBinding(binding)
                .withCardinality(newCardinalityBuilder().withLower(lower).withUpper(upper).build()).build();
        newMappedTransferObjectTypeBuilder().withName("Cart").withEntityType(order).withRelations(relation).build();

        assertEquals(add, RelationHelper.isAddAllowed(relation), "add");
        assertEquals(remove, RelationHelper.isRemoveAllowed(relation), "remove");
    }
}
