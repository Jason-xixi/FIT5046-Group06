package com.example.fit5046assignment

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class WishListViewModel: ViewModel() {
    private val _wishList = mutableStateOf<List<Tree>>(emptyList())
    val wishList: List<Tree> get() = _wishList.value

    fun addToWishList(tree: Tree) {
        _wishList.value = _wishList.value + tree
    }
}