package com.zion830.threedollars.ui.home.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import com.threedollar.common.listener.OnItemClickListener
import com.threedollar.domain.address.model.AddressPlaceModel
import com.zion830.threedollars.R
import com.zion830.threedollars.databinding.ItemSearchByAddressBinding
import zion830.com.common.base.BaseDiffUtilCallback
import zion830.com.common.base.BaseViewHolder

class SearchAddressRecyclerAdapter(
    private val clickListener: OnItemClickListener<AddressPlaceModel>
) : ListAdapter<AddressPlaceModel, BaseViewHolder<ItemSearchByAddressBinding, AddressPlaceModel>>(BaseDiffUtilCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<ItemSearchByAddressBinding, AddressPlaceModel> {
        return object : BaseViewHolder<ItemSearchByAddressBinding, AddressPlaceModel>(R.layout.item_search_by_address, parent) {

        }
    }

    override fun onBindViewHolder(holder: BaseViewHolder<ItemSearchByAddressBinding, AddressPlaceModel>, position: Int) {
        holder.bind(getItem(position), clickListener)
    }
}