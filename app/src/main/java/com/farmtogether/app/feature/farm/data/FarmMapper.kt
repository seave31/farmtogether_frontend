package com.farmtogether.app.feature.farm.data

import com.farmtogether.app.feature.farm.data.dto.FarmDto
import com.farmtogether.app.feature.farm.data.dto.PlotDto
import com.farmtogether.app.feature.farm.domain.model.Farm
import com.farmtogether.app.feature.farm.domain.model.Plot

fun FarmDto.toDomain(): Farm = Farm(
    id = id,
    name = name,
    province = province,
    areaHa = areaHa,
    plotCount = plotCount,
    animalCount = animalCount,
)

fun PlotDto.toDomain(): Plot = Plot(id = id, farmId = farmId, name = name, areaHa = areaHa, soilType = soilType)
