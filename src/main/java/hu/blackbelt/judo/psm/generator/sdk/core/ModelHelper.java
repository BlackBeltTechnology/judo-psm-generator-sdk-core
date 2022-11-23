package hu.blackbelt.judo.psm.generator.sdk.core;

import com.github.jknack.handlebars.ValueResolver;
import hu.blackbelt.judo.meta.psm.derived.StaticData;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.*;
import hu.blackbelt.judo.meta.psm.service.*;
import hu.blackbelt.judo.meta.psm.support.PsmModelResourceSupport;
import hu.blackbelt.judo.meta.psm.type.*;
import lombok.extern.java.Log;
import org.eclipse.emf.ecore.EObject;

import java.util.*;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.sdk.core.ObjectTypeHelper.isDao;
import static hu.blackbelt.judo.psm.generator.sdk.core.RelationHelper.isDerived;
import static hu.blackbelt.judo.psm.generator.sdk.core.RelationHelper.isParametrizedRelation;

@Log
public class ModelHelper implements ValueResolver {

    @Override
    public Object resolve(Object context, String name) {
        if (context instanceof Model) {
            Model model = (Model) context;
            if ("allUnmappedTransferObjectType".equals(name)) {
                return allUnmappedTransferObjectType(model);
            } else if ("allTransferObjectType".equals(name)) {
                return allTransferObjectType(model);
            } else if ("allStaticNavigation".equals(name)) {
                return allStaticNavigation(model);
            } else if ("allStaticData".equals(name)) {
                return allStaticData(model);
            } else if ("allEnumType".equals(name)) {
                return allEnumType(model);
            } else if ("allAttributeTransferObjectType".equals(name)) {
                return allAttributeTransferObjectType(model);
            } else if ("allInitializerTransferObjectType".equals(name)) {
                return allInitializerTransferObjectType(model);
            } else if ("allFaultTransferObjectType".equals(name)) {
                return allFaultTransferObjectType(model);
            } else if ("allMappedTransferObjectType".equals(name)) {
                return allMappedTransferObjectType(model);
            } else if ("allTransferRelationForQuery".equals(name)) {
                return allTransferRelationForQuery(model);
            } else if ("allRelationTransferObjectType".equals(name)) {
                return allRelationTransferObjectType(model);
            }
        }
        if (context instanceof NamespaceElement) {
            NamespaceElement namespaceElement = (NamespaceElement) context;
            if ("hasDocumentation".equals(name)) {
                return hasDocumentation(namespaceElement);
            }
        }
        if (context instanceof NamedElement) {
            NamedElement namedElement = (NamedElement) context;
            if ("documentation".equals(name)) {
                return documentation(namedElement);
            }
        }

        return UNRESOLVED;
    }

    @Override
    public Object resolve(final Object context) {
        return UNRESOLVED;
    }

    @Override
    public Set<Map.Entry<String, Object>> propertySet(Object context) {
        return new HashSet<>();
    }

    public synchronized static PsmModelResourceSupport modelWrapper(Model model) {
        PsmModelResourceSupport modelWrapper = PsmModelResourceSupport.psmModelResourceSupportBuilder()
                .resourceSet(model.eResource().getResourceSet()).uri(model.eResource().getURI())
                .build();
        return modelWrapper;
    }

    @SuppressWarnings("unchecked")
    public static <T extends EObject> T getSpecifiedContainer(EObject object, Class<T> clazz) {
        EObject root = object;
        while (root.eContainer() != null) {
            if (clazz.isAssignableFrom(root.getClass())) {
                return (T) root;
            }
            root = root.eContainer();
        }
        if (clazz.isAssignableFrom(root.getClass())) {
            return (T) root;
        }
        return null;
    }

    public static List<TransferObjectType> allUnmappedTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceUnmappedTransferObjectType().collect(Collectors.toList());
    }

    public static List<TransferObjectType> allTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType().collect(Collectors.toList());
    }


    public static List<StaticNavigation> allStaticNavigation(Model model) {
        return modelWrapper(model).getStreamOfPsmDerivedStaticNavigation()
                .collect(Collectors.toList());
    }

    public static List<StaticData> allStaticData(Model model) {
        return modelWrapper(model).getStreamOfPsmDerivedStaticData()
                .collect(Collectors.toList());
    }

    public static List<EnumerationType> allEnumType(Model model) {
        return modelWrapper(model).getStreamOfPsmTypeEnumerationType()
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allAttributeTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(ObjectTypeHelper::isDao)
                .filter(t -> t.getAttributes().size() > 0)
                .collect(Collectors.toList());
    }

    public static String documentation(NamedElement namedElement) {
        return namedElement.getDocumentation();
    }

    public static boolean hasDocumentation(NamespaceElement namespaceElement) {
        if (namespaceElement == null) {
            return false;
        }
        return namespaceElement.getDocumentation() != null &&
                namespaceElement.getDocumentation().trim().length() > 0;
    }

    public static List<TransferObjectType> allInitializerTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(ObjectTypeHelper::isInitializer)
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allFaultTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(ObjectTypeHelper::isDao)
                .filter(t -> t.getOperations().stream().filter(o -> o.getBehaviour() == null).count() > 0)
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allMappedTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceMappedTransferObjectType().collect(Collectors.toList());
    }

    public static List<TransferObjectRelation> allTransferRelationForQuery(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectRelation()
                .filter(r -> (!r.isEmbedded() || isDerived(r)) && r.isCollection())
                .filter(r -> isDao((TransferObjectType) r.eContainer()))
                .filter(r -> isParametrizedRelation(r))
                .collect(Collectors.toList());
    }

    public static List<TransferObjectType> allRelationTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(ObjectTypeHelper::isDao)
                .filter(t -> t.getRelations().size() > 0)
                .collect(Collectors.toList());
    }

}
