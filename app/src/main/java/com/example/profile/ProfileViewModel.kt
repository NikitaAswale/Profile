package com.example.profile


import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProfileViewModel : ViewModel() {

    var db = Firebase.firestore

    private val _nameInput = MutableStateFlow("")
    private val _emailInput = MutableStateFlow("")
    private val _ageInput = MutableStateFlow("")
    private val _status = MutableStateFlow<String?>(null)

    private val _profile = MutableStateFlow<List<UserProfile>>(emptyList())
    val profile: StateFlow<List<UserProfile>> = _profile.asStateFlow()

    init {
        fetchProfile()
    }

    fun updateName(name: String) {
        _nameInput.value = name
    }

    fun updateEmail(email: String) {
        _emailInput.value = email
    }

    fun updateAge(age: String) {
        _ageInput.value = age
    }

    fun saveProfile() {
        val name = _nameInput.value.trim()
        val email = _emailInput.value.trim()
        val age = _ageInput.value.trim()

        if (name.isEmpty() || email.isEmpty() || age.isEmpty()) {
            _status.value = "Please fill all fields"
            return
        }

        val profileMap = hashMapOf(
            "name" to name,
            "email" to email,
            "age" to age
        )

        db.collection("profile")
            .add(profileMap)
            .addOnSuccessListener {
                _status.value = "Profile saved successfully!"
                _nameInput.value = ""
                _emailInput.value = ""
                _ageInput.value = ""
            }
            .addOnFailureListener { e ->
                _status.value = "Error: ${e.message}"
            }
    }

    fun fetchProfile() {
        db.collection("profile")
            .get()
            .addOnSuccessListener { result ->
                val list = mutableListOf<UserProfile>()
                for (doc in result.documents) {
                    val name = doc.getString("name") ?: ""
                    val email = doc.getString("email") ?: ""
                    val age = doc.getString("age") ?: ""
                    list.add(

                        UserProfile(
                            name = name,
                            email = email,
                            age = age,
                        )
                    )
                }
                _profile.value = list
                _status.value = null
            }
            .addOnFailureListener { e ->
                _status.value = "Error: ${e.message}"
            }
    }

    fun clearStatus() {
        _status.value = null
    }

    fun deleteProfile(id: String) {
        if (id.isEmpty()) {
            return
        } else {
            db.collection("profiles")
                .document(id)
                .delete()
                .addOnSuccessListener {
                    _status.value = "Note deleted successfully!"
                    fetchProfile()
                }
                .addOnFailureListener { e ->
                    _status.value = "Error: ${e.message}"
                }
        }
    }
}