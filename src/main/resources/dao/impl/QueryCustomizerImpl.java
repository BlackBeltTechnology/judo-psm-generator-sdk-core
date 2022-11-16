public static class QueryCustomizerImpl implements [%= dtoTypeName %].[%= name %].QueryCustomizer {

protected final hu.blackbelt.judo.meta.asm.runtime.AsmUtils asmUtils;
protected final hu.blackbelt.judo.dao.api.DAO<java.util.UUID> dao;
protected final hu.blackbelt.judo.dao.api.PayloadValidator payloadValidator;

protected java.util.List<java.lang.String> filters = new java.util.ArrayList<>();
protected java.util.List<hu.blackbelt.judo.dao.api.DAO.OrderBy> orderByList = new java.util.ArrayList<>();
protected java.util.Map<java.lang.String, java.lang.Object> mask;
protected java.lang.Integer limit;
protected java.lang.Integer offset;

public QueryCustomizerImpl(hu.blackbelt.judo.meta.asm.runtime.AsmUtils asmUtils, hu.blackbelt.judo.dao.api.DAO<java.util.UUID> dao, hu.blackbelt.judo.dao.api.PayloadValidator payloadValidator) {
        this.asmUtils = asmUtils;
        this.dao = dao;
        this.payloadValidator = payloadValidator;
        }

        [%
        var t = TemplateFactory.load("dao/QueryCustomizerBuilderImpl.java.egl");
        var queryCustomizer = dtoTypeName + "." + name + ".QueryCustomizer";
        var queryCustomizerDto = dto;
        out.print(t.process);
        %]

/**
 * {@inheritdoc}
 */
@Override
public java.util.List<[%= dtoTypeName %]> execute() {
        hu.blackbelt.judo.dao.api.DAO.Seek.SeekBuilder seekBuilder = null;
        if (limit != null) {
        seekBuilder = hu.blackbelt.judo.dao.api.DAO.Seek.builder().limit(limit);
        }
        if (seekBuilder != null && offset != null) {
        seekBuilder.offset(offset);
        }
        return java.util.Collections.unmodifiableList(dao.search((org.eclipse.emf.ecore.EClass) asmUtils.resolve("[%= asmUtils.getClassifierFQName(dto) %]").get(), hu.blackbelt.judo.dao.api.DAO.QueryCustomizer.<java.util.UUID>builder()
        .filter(!filters.isEmpty() ? filters.stream().collect(java.util.stream.Collectors.joining(" and ")) : null)
        .orderByList(orderByList)
        .mask(mask)
        .seek(seekBuilder != null ? seekBuilder.build() : null)
        .build())
        .stream()
        .map(payload -> [%= sdkUtil %].fromPayload([%= dtoTypeName %].class, payload))
        .collect(java.util.stream.Collectors.toList()));
        }

/**
 * {@inheritdoc}
 */
@Override
public long count() {
        return dao.count((org.eclipse.emf.ecore.EClass) asmUtils.resolve("[%= asmUtils.getClassifierFQName(dto) %]").get(), hu.blackbelt.judo.dao.api.DAO.QueryCustomizer.<java.util.UUID>builder()
        .filter(!filters.isEmpty() ? filters.stream().collect(java.util.stream.Collectors.joining(" and ")) : null)
        .build());
        }

        }