package com.example.habby_app.presentation.ViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.habby_app.Domain.HomeDomain
import com.example.habby_app.Domain.ItemDomain
import com.example.habby_app.R
import com.example.habby_app.data.repository.HomeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * This function fetches and stores the data that will be used in the UI
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HomeRepository) : ViewModel() {
        private val _tree = MutableStateFlow<List<HomeDomain>>(emptyList())

        val tree: StateFlow<List<HomeDomain>> = _tree
        private val _activeItem = MutableStateFlow<ItemDomain?>(null)
        val activeItem: StateFlow<ItemDomain?> = _activeItem


        private val _isLoading = MutableStateFlow(false)
        val isLoading: StateFlow<Boolean> = _isLoading

        private val _notificationMessage = MutableStateFlow<String?>(null)
        val notificationMessage: StateFlow<String?> = _notificationMessage


    /**
     * This function loads the the TreeLevel
     */
    fun loadTreeLevel() {
            viewModelScope.launch {
                Log.d("HomeViewModel", "Loading tree level...")
                _isLoading.value = true
                val result = repository.getTreeLevel()
                val itemResult = repository.getItem()
                Log.d("HomeViewModel", "Resultado del ítem: $itemResult")
                Log.d("HomeViewModel", "Resultado del árbol: $result")
                _tree.value = result
                _activeItem.value = itemResult.firstOrNull()
                _isLoading.value = false
            }
        }
    /**
     *
     * Init the logic to equip a specific item in a *coroutine* scope
     *
     * Use the repository to perform the API call that registers the use of the item
     * If the operation is successful, reload the information of the active item and notify success
     * If it fails, notify the error, work with
     *
     * idItem -> The identificator unique of the item to be equipped or activated
     */
        fun equipItem(idItem: Int) {
            viewModelScope.launch {
                Log.d("HomeViewModel", "Equipando item: $idItem")
                val success = repository.useItem(idItem)
                if (success) {
                    Log.d("HomeViewModel", "Item equipado exitosamente, refrescando...")
                    val itemResult = repository.getItem()
                    _activeItem.value = itemResult.firstOrNull()
                    _notificationMessage.value = "Item equipped successfully"
                } else {
                    Log.e("HomeViewModel", "Error al equipar item")
                    _notificationMessage.value = "Failed to equip item"
                }
            }
        }

        /**
         *
         * Init the logic to remove the active item in a *coroutine* scope
         *
         * Use the repository to perform the API call that removes the active item
         * If the operation is successful, reload the information of the active item and notify success
         * If it fails, notify the error
         *
         */

        fun removeActiveItem() {
            viewModelScope.launch {
                Log.d("HomeViewModel", "Removiendo item activo")
                val success = repository.removeActiveItem()
                if (success) {
                    Log.d("HomeViewModel", "Item removido exitosamente, refrescando...")
                    val itemResult = repository.getItem()
                    _activeItem.value = itemResult.firstOrNull()
                    _notificationMessage.value = "Item removed successfully"
                } else {
                    Log.e("HomeViewModel", "Error al remover item activo")
                    _notificationMessage.value = "Failed to remove item"
                }
            }
        }

        // Clear notification message after it has been handled
        fun clearNotificationMessage() {
            _notificationMessage.value = null
        }

    /**
     * This function gets the currentXP from the user, then gets the range
     * in which it is to ensure the progress bar shows a relative progress
     * from the currentXP to the next level for the tree to change.
     */
    fun getRelativeProgress(currentXP: Int): Pair<Int, Int> {
        val (min, max) = getTreeBarRange(currentXP)
        val top = max ?: (min + 1000)
        val progress = (currentXP - min).coerceAtLeast(0)
        val total = top - min
        return Pair(progress, total)
    }

    /**
     * This function fetches the correct Drawable of the tree
     * depending on the level the user is at.
     */
    fun getTreeDrawableForLevel(level: Int): Int {
            return when (level) {
                in 1..1000      -> R.drawable.estado1contaminacion
                in 1001..2000   -> R.drawable.estado2sincontaminacion
                in 2001..3000   -> R.drawable.estado3primerassemillas
                in 3001..4000   -> R.drawable.estado4preocupacion
                in 4001..5000   -> R.drawable.estado5recuperacion
                in 5001..6000   -> R.drawable.estado6recuperacion
                in 6001..7000   -> R.drawable.estado7recuperacion2
                in 7001..8000   -> R.drawable.estado8recuperacion3
                in 8001..9000   -> R.drawable.estado9estable
                in 9001..10000  -> R.drawable.estado10estableagua
                in 10001..11000 -> R.drawable.estado11estableprimerosarboles
                in 11001..12000 -> R.drawable.estado12estable
                in 12001..13000 -> R.drawable.estado13floreciente
                in 13001..14000 -> R.drawable.estado14floreciente
                in 14001..15000 -> R.drawable.estado15floreciente
                else            -> R.drawable.estado16floreciente
            }
        }

    /**
     * This function fetches the current range depending on the
     * user's level.
     */
    fun getTreeBarRange(level: Int): Pair<Int, Int?> {
        return when (level) {
            in 1..1000      -> Pair(1, 1000)
            in 1001..2000   -> Pair(1001, 2000)
            in 2001..3000   -> Pair(2001, 3000)
            in 3001..4000   -> Pair(3001, 4000)
            in 4001..5000   -> Pair(4001, 5000)
            in 5001..6000   -> Pair(5001, 6000)
            in 6001..7000   -> Pair(6001, 7000)
            in 7001..8000   -> Pair(7001, 8000)
            in 8001..9000   -> Pair(8001, 9000)
            in 9001..10000  -> Pair(9001, 10000)
            in 10001..11000 -> Pair(10001, 11000)
            in 11001..12000 -> Pair(11001, 12000)
            in 12001..13000 -> Pair(12001, 13000)
            in 13001..14000 -> Pair(13001, 14000)
            in 14001..15000 -> Pair(14001, 15000)
            else            -> Pair(15001, null) // nivel 16 = infinito
        }
    }



}
