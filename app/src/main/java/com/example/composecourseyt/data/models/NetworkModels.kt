package com.example.composecourseyt.data.models

import kotlinx.serialization.Serializable

@Serializable
data class RegisterOptionsResponse(
    val challenge: String,
    val rp: RpEntity,
    val user: UserEntity,
    val pubKeyCredParams: List<PubKeyCredParam>,
    val timeout: Long? = null,
    val authenticatorSelection: AuthenticatorSelection? = null,
    val attestation: String? = null
)

@Serializable
data class RpEntity(val name: String, val id: String)

@Serializable
data class UserEntity(val id: String, val name: String, val displayName: String)

@Serializable
data class PubKeyCredParam(val type: String, val alg: Int)

@Serializable
data class AuthenticatorSelection(
    val residentKey: String? = null,
    val userVerification: String? = null,
    val authenticatorAttachment: String? = null
)

@Serializable
data class VerificationResponse(val success: Boolean, val token: String? = null, val error: String? = null)
