package hu.blackbelt.judo.psm.generator.sdk.core.api;

/*-
 * #%L
 * JUDO PSM Generator SDK Core API
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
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

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import hu.blackbelt.judo.generator.commons.annotations.TemplateHelper;
import hu.blackbelt.judo.meta.psm.namespace.Model;
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;
import hu.blackbelt.judo.meta.psm.namespace.Namespace;
import hu.blackbelt.judo.meta.psm.service.BoundTransferOperation;
import hu.blackbelt.judo.meta.psm.service.TransferObjectType;
import hu.blackbelt.judo.meta.psm.service.TransferOperation;
import hu.blackbelt.judo.meta.psm.service.UnboundOperation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaApiHelper.*;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.fqName;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.JavaNamespaceHelper.safeName;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.ModelHelper.modelWrapper;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.ObjectTypeHelper.getEntity;
import static hu.blackbelt.judo.psm.generator.sdk.core.api.ObjectTypeHelper.isEntity;

@TemplateHelper
public class OperationHelper {

    public static Boolean hasReturn(TransferOperation transferOperation) {
        return transferOperation.getOutput() != null;
    }

    public static String operationName(TransferOperation transferOperation) {
        return transferOperation.getName();
    }

    public static Boolean isBoundOperation(TransferOperation transferOperation) {
        return transferOperation instanceof BoundTransferOperation;
    }

    public static Boolean isUnboundOperation(TransferOperation transferOperation) {
        return transferOperation instanceof UnboundOperation;
    }

    public static Boolean isCustomOperation(TransferOperation transferOperation) {
        return transferOperation.getImplementation() != null &&
                transferOperation.getImplementation().isCustomImplementation();
    }


    public static Boolean hasParam(TransferOperation transferOperation) {
        return transferOperation.getInput() != null;
    }

    public static boolean hasFaults(TransferOperation transferOperation) {
        return transferOperation.getFaults().size() > 0;
    }

    public static String operationThrows(TransferOperation transferOperation) {
        if (hasFaults(transferOperation)) {
            return "throws " + transferOperation.getFaults().stream().map(f ->  exceptionClassFqName(f.getType())).collect(Collectors.joining(", "));
        } else {
            return "";
        }
    }

    public static List<TransferObjectType> allOperationTransferObjectType(Model model) {
        return modelWrapper(model).getStreamOfPsmServiceTransferObjectType()
                .filter(ObjectTypeHelper::isDao)
                .filter(t -> t.getOperations().stream().filter(o -> o.getBehaviour() == null).count() > 0)
                .collect(Collectors.toList());
    }

    private static CacheLoader<TransferOperation, Map<String, String>> operationInfoCacheLoader = new CacheLoader<TransferOperation, Map<String, String>>() {
        @Override
        public Map<String, String> load(TransferOperation key) {
            return calculateOperationInfo(key);
        }
    };

    private static LoadingCache<TransferOperation, Map<String, String>> operationInfoCache = CacheBuilder.newBuilder().build(operationInfoCacheLoader);

    private static Map<String, String> calculateOperationInfo(TransferOperation transferOperation) {
        Map<String, String> map = new HashMap<>();
        boolean opHasParam = transferOperation.getInput() != null;
        boolean opHasParamMany = opHasParam && (transferOperation.getInput().getCardinality().getUpper() == -1
                || transferOperation.getInput().getCardinality().getUpper() > 1);
        String extendedInterface = "";
        String extendedMethod = "";
        String operationMethod = "";
        String wrapperImpl = "";
        String exchangeFunctionImpl = "";
        boolean opHasReturn = transferOperation.getOutput() != null;
        boolean opIsBound = isBoundOperation(transferOperation);
        boolean opIsMany = opHasReturn && (transferOperation.getOutput().getCardinality().getUpper() == -1
                || transferOperation.getOutput().getCardinality().getUpper() > 1);

        if (opHasParam) {
            String inputType = namedElementApiFqName(transferOperation.getInput().getType());
            map.put("InputTypeSingle", inputType);
            if (opHasParamMany) {
                inputType = "java.util.Collection<" + inputType + ">";
            }
            map.put("InputType", inputType);
            map.put("InputName", safeName(transferOperation.getInput().getName()));
        }
        if (opHasReturn) {
            String returnTypeName = namedElementApiFqName(transferOperation.getOutput().getType());
            map.put("ReturnTypeSingle", returnTypeName);
            if (opIsMany) {
                returnTypeName = "java.util.Collection<" + returnTypeName + ">";
            }
            map.put("ReturnType", returnTypeName);
            map.put("ReturnName", safeName(transferOperation.getOutput().getName()));
        }
        map.put("ThisType", namedElementApiFqName((TransferObjectType) transferOperation.eContainer()));

        String opReturnTemplate = "";
        if (opIsMany) {
            opReturnTemplate =
                    "java.util.Map<String, Object> result = {Call}\n"+
                            "        java.util.Collection<java.util.Map<String, Object>> outputPayloads = (java.util.Collection<java.util.Map<String, Object>>) result.get(\"{ReturnName}\");\n" +
                            "        return outputPayloads.stream().map(payload -> {ReturnTypeSingle}.from(payload)).collect(java.util.stream.Collectors.toList());";
        } else {
            opReturnTemplate =
                    "java.util.Map<String, Object> result = {Call}\n" +
                            "        java.util.Map<String, Object> outputPayload = (java.util.Map<String, Object>) result.get(\"{ReturnName}\");\n" +
                            "        return {ReturnTypeSingle}.from(outputPayload);";
        }
        String exchangeReturn;
        String exchangeVariable;
        if (opHasReturn) {
            String exchangeReturnMap = opHasParamMany ? "result.stream().map( r -> {ReturnTypeSingle}.toMap(r) )" : "{ReturnTypeSingle}.toMap(result)";
            exchangeVariable = "        {ReturnType} result = ";
            exchangeReturn = "        return hu.blackbelt.judo.dao.api.Payload.map(\"{ReturnName}\", result != null ? " + exchangeReturnMap + " : hu.blackbelt.judo.dao.api.Payload.empty());";
        } else {
            exchangeVariable = "";
            exchangeReturn = "        return hu.blackbelt.judo.dao.api.Payload.empty();";
        }

        String exchangeInput;
        if (opHasParam) {
            if (opHasParamMany) {
                exchangeInput = "exchange.getAsCollectionPayload(\"{InputName}\").stream().map(payload -> ({InputTypeSingle}.from(payload)).collect(java.util.stream.Collectors.toList())";
            } else {
                exchangeInput = "{InputTypeSingle}.from((java.util.Map<String, Object>) exchange.get(\"{InputName}\"))";
            }
        } else {
            exchangeInput = "";
        }

        String exchangeThis = "";
        if (opIsBound) {
            exchangeThis = "java.util.Map<String, Object> thisPayload = (java.util.Map<String, Object>) exchange.get(\"__this\");\n" +
                    "        {ThisType} _this = {ThisType}.from(thisPayload);\n";
        }
        if (opIsBound && opHasParam) {
            String inputNameMap = opHasParamMany ? "input.stream().map( i -> {InputTypeSingle}.toMap(i) )" : "{InputTypeSingle}.toMap({InputName})";
            String call = "dispatcher.callOperation(fqName, asMap(\"__identifier\", _this.identifier().getIdentifier(), \"__this\", {ThisType}.toMap(_this), \"__entityType\", _this.identifier().getEntityType(), \"{InputName}\", " + inputNameMap + "));";
            if (!opHasReturn) {
                extendedInterface = "java.util.function.BiConsumer<{ThisType}, {InputType}>";
                extendedMethod = "void accept({ThisType} _this, {InputType} {InputName})";
                operationMethod = "void {OpName}({ThisType} _this, {InputType} {InputName})";
                wrapperImpl = call;
                exchangeFunctionImpl =
                        exchangeThis +
                                "        operation.accept(_this, " + exchangeInput + ");\n" +
                                exchangeReturn;
            } else {
                extendedInterface = "java.util.function.BiFunction<{ThisType}, {InputType}, {ReturnType}>";
                extendedMethod = "{ReturnType} apply({ThisType} _this, {InputType} {InputName})";
                operationMethod = "{ReturnType} {OpName}({ThisType} _this, {InputType} {InputName})";
                wrapperImpl =  opReturnTemplate.replaceAll("\\{Call\\}", call);
                exchangeFunctionImpl =
                        exchangeThis +
                                exchangeVariable + "operation.apply(_this, " + exchangeInput + ");\n" +
                                exchangeReturn;
            }

        } else if (opIsBound && !opHasParam) {
            String call = "dispatcher.callOperation(fqName, asMap(\"__identifier\", _this.identifier().getIdentifier(), \"__this\", {ThisType}.toMap(_this), \"__entityType\", _this.identifier().getEntityType()));";
            if (!opHasReturn) {
                extendedInterface = "java.util.function.Consumer<{ThisType}>";
                extendedMethod = "void accept({ThisType} _this)";
                operationMethod = "void {OpName}({ThisType} _this)";
                wrapperImpl = call;
                exchangeFunctionImpl =
                        exchangeThis +
                                "        operation.accept(_this);\n" +
                                exchangeReturn;
            } else {
                extendedInterface = "java.util.function.Function<{ThisType}, {ReturnType}>";
                extendedMethod = "{ReturnType} apply({ThisType} _this)";
                operationMethod = "{ReturnType} {OpName}({ThisType} _this)";
                wrapperImpl =  opReturnTemplate.replaceAll("\\{Call\\}", call);
                exchangeFunctionImpl =
                        exchangeThis +
                                exchangeVariable + "operation.apply(_this);\n" +
                                exchangeReturn;
            }

        } else if (!opIsBound && opHasParam) {
            String inputNameMap = opHasParamMany ? "input.stream().map( i -> {InputTypeSingle}.toMap(i) )" : "{InputTypeSingle}.toMap({InputName})";
            String call = "dispatcher.callOperation(fqName, asMap(\"{InputName}\", " + inputNameMap + "));";
            if (!opHasReturn) {
                extendedInterface = "java.util.function.Consumer<{InputType}>";
                extendedMethod = "void accept({InputType} {InputName})";
                operationMethod = "void {OpName}({InputType} {InputName})";
                wrapperImpl =  call;
                exchangeFunctionImpl =
                        exchangeThis +
                                exchangeVariable + "operation.accept(" + exchangeInput + ");\n" +
                                exchangeReturn;
            } else {
                extendedInterface = "java.util.function.Function<{InputType}, {ReturnType}>";
                extendedMethod = "{ReturnType} apply({InputType} {InputName})";
                operationMethod = "{ReturnType} {OpName}({InputType} {InputName})";
                wrapperImpl =  opReturnTemplate.replaceAll("\\{Call\\}", call);
                exchangeFunctionImpl =
                        exchangeThis +
                                exchangeVariable + "operation.apply(" + exchangeInput + ");\n" +
                                exchangeReturn;
            }
        } else if (!opIsBound && !opHasParam) {
            String call = "dispatcher.callOperation(fqName, hu.blackbelt.judo.dao.api.Payload.empty());";
            if (!opHasReturn) {
                extendedInterface = "Runnable";
                extendedMethod = "void run()";
                operationMethod = "void {OpName}()";
                wrapperImpl = call;
                exchangeFunctionImpl = "operation.run();" +
                        exchangeReturn;
            } else {
                extendedInterface = "java.util.function.Supplier<{ReturnType}>";
                extendedMethod = "{ReturnType} get()";
                operationMethod = "{ReturnType} {OpName}()";
                wrapperImpl = opReturnTemplate.replaceAll("\\{Call\\}", call);
                exchangeFunctionImpl =
                        exchangeVariable + "operation.get();\n" +
                                exchangeReturn;
            }
        }
        map.put("operation", transferOperation.getName());
        map.put("packageName", namedElementApiPackageName((TransferObjectType) transferOperation.eContainer()));

        map.put("extendedInterface", replacePlaceholders(extendedInterface, map));
        map.put("extendedMethod", replacePlaceholders(extendedMethod, map));
        map.put("wrapperImpl", replacePlaceholders(wrapperImpl, map));
        map.put("exchangeFunctionImpl", replacePlaceholders(exchangeFunctionImpl, map));
        map.put("operationMethod", replacePlaceholders(operationMethod, map));

        return map;
    }

    private static String replacePlaceholders(String input, Map<String, String> map) {
        String result = input;
        result = result.replaceAll("\\{InputName\\}", map.get("InputName"));
        result = result.replaceAll("\\{ReturnType\\}", map.get("ReturnType"));
        result = result.replaceAll("\\{ReturnTypeSingle\\}", map.get("ReturnTypeSingle"));
        result = result.replaceAll("\\{ReturnName\\}", map.get("ReturnName"));
        result = result.replaceAll("\\{ThisType\\}", map.get("ThisType"));
        result = result.replaceAll("\\{InputType\\}", map.get("InputType"));
        result = result.replaceAll("\\{InputTypeSingle\\}", map.get("InputTypeSingle"));
        result = result.replaceAll("\\{OpName\\}", map.get("operation"));
        return result;
    }

    public static Map<String, String> operationInfo(TransferOperation transferOperation) {
        try {
            return operationInfoCache.get(transferOperation);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }


    public static String operationMethod(TransferOperation transferOperation) {
        return operationInfo(transferOperation).get("operationMethod");
    }

    public static String operation(TransferOperation transferOperation) {
        return operationInfo(transferOperation).get("operation");
    }

    public static String packageName(TransferOperation transferOperation) {
        return operationInfo(transferOperation).get("packageName");
    }

    public static String extendedInterface(TransferOperation transferOperation) {
        return operationInfo(transferOperation).get("extendedInterface");
    }

    public static String extendedMethod(TransferOperation transferOperation) {
        return operationInfo(transferOperation).get("extendedMethod");
    }

    public static String wrapperImpl(TransferOperation transferOperation) {
        return operationInfo(transferOperation).get("wrapperImpl");
    }

    public static String exchangeFunctionImpl(TransferOperation transferOperation) {
        return operationInfo(transferOperation).get("exchangeFunctionImpl");
    }

    public static String operationAsmFqName(TransferOperation transferOperation) {
        TransferObjectType transferObjectType = (TransferObjectType) transferOperation.eContainer();
        NamedElement namedElement = transferObjectType;
        if (isEntity(transferObjectType) && isBoundOperation(transferOperation)) {
            namedElement = getEntity(transferObjectType);
        }
        return fqName((Namespace) namedElement.eContainer(), ".", false) + '.' + namedElement.getName() + "#" + transferOperation.getName();
    }

}
