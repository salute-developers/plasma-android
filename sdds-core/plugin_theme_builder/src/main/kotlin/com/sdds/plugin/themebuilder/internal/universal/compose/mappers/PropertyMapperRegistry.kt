package com.sdds.plugin.themebuilder.internal.universal.compose.mappers

import com.sdds.plugin.themebuilder.DimensionsConfig
import com.sdds.plugin.themebuilder.internal.dimens.DimensAggregator
import com.sdds.plugin.themebuilder.internal.universal.compose.ComposeComponentMeta
import com.sdds.plugin.themebuilder.internal.universal.compose.ImportCollector
import com.sdds.plugin.themebuilder.internal.universal.compose.allStateEnums
import com.sdds.plugin.themebuilder.internal.utils.ResourceReferenceProvider

internal class PropertyMapperRegistry(
    private val componentMeta: ComposeComponentMeta,
    private val themeClassName: String,
    private val componentName: String,
    private val componentXmlPrefix: String,
    private val dimensAggregator: DimensAggregator,
    private val dimensionsConfig: DimensionsConfig,
    private val resourceReferenceProvider: ResourceReferenceProvider,
    private val themeStylesPackage: String,
    private val packageLookup: Map<String, String> = emptyMap(),
    private val multiplatform: Boolean = false,
) {
    data class Mappers(
        val colorMapper: ColorPropertyMapper,
        val dimensionMapper: DimensionPropertyMapper,
        val typographyMapper: TypographyPropertyMapper,
        val shapeMapper: ShapePropertyMapper,
        val shadowMapper: ShadowPropertyMapper,
        val booleanMapper: BooleanPropertyMapper,
        val integerMapper: IntegerPropertyMapper,
        val floatMapper: FloatPropertyMapper,
        val iconMapper: IconPropertyMapper,
        val componentStyleMapper: ComponentStyleMapper,
        val valueMapper: ValuePropertyMapper,
    )

    fun createMappers(importCollector: ImportCollector): Mappers {
        val stateEnums = componentMeta.allStateEnums
        return Mappers(
            colorMapper = ColorPropertyMapper(stateEnums, themeClassName),
            dimensionMapper = DimensionPropertyMapper(
                componentName = componentName,
                dimensAggregator = dimensAggregator,
                dimensionsConfig = dimensionsConfig,
                resourceReferenceProvider = resourceReferenceProvider,
                componentXmlPrefix = componentXmlPrefix,
                stateEnums = stateEnums,
            ),
            typographyMapper = TypographyPropertyMapper(stateEnums, themeClassName),
            shapeMapper = ShapePropertyMapper(
                stateEnums = stateEnums,
                importCollector = importCollector,
                themeClassName = themeClassName,
                dimensAggregator = dimensAggregator,
                dimensionsConfig = dimensionsConfig,
                resourceReferenceProvider = resourceReferenceProvider,
                componentXmlPrefix = componentXmlPrefix,
            ),
            shadowMapper = ShadowPropertyMapper(stateEnums, themeClassName),
            booleanMapper = BooleanPropertyMapper(stateEnums),
            integerMapper = IntegerPropertyMapper(stateEnums),
            floatMapper = FloatPropertyMapper(stateEnums),
            iconMapper = IconPropertyMapper(stateEnums, importCollector, multiplatform),
            componentStyleMapper = ComponentStyleMapper(stateEnums, importCollector, themeStylesPackage, packageLookup),
            valueMapper = ValuePropertyMapper(stateEnums, importCollector),
        )
    }
}
