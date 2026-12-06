package com.threedollar.data.community

import com.threedollar.data.community.mapper.asModel
import com.threedollar.network.data.advertisement.AdvertisementResponse
import org.junit.Assert.assertEquals
import org.junit.Test

class CommunityAdvertisementMapperTest {

    @Test
    fun `TH869_TC11_exposureIndex가_없으면_두번째칸_1로_매핑한다`() {
        val withoutMetadata = AdvertisementResponse.Advertisement(advertisementId = 1, metadata = null)
        val withoutIndex = AdvertisementResponse.Advertisement(
            advertisementId = 2,
            metadata = AdvertisementResponse.Advertisement.MetaData(exposureIndex = null),
        )

        val models = listOf(withoutMetadata, withoutIndex).map { it.asModel() }

        assertEquals(listOf(1, 1), models.map { it.metadata.exposureIndex })
    }

    @Test
    fun `TH869_TC2_exposureIndex가_있으면_그대로_매핑한다`() {
        val response = AdvertisementResponse.Advertisement(
            advertisementId = 1,
            metadata = AdvertisementResponse.Advertisement.MetaData(exposureIndex = 3),
        )

        val model = response.asModel()

        assertEquals(3, model.metadata.exposureIndex)
    }
}
