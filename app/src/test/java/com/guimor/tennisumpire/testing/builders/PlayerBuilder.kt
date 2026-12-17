package com.guimor.tennisumpire.testing.builders

import android.net.Uri
import com.guimor.tennisumpire.data.local.player.Player
import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import java.time.LocalDate

/**
 * Configurable test player with realistic defaults. Every setter returns the builder so a
 * test only needs to override the values it cares about.
 */
class PlayerBuilder {
    private var uid: Int = 1
    private var firstName: String = "Nina"
    private var lastName: String = "Larsson"
    private var birthdate: LocalDate? = LocalDate.of(2005, 9, 7)
    private var height: Float? = 1.79f
    private var weight: Float? = 67f
    private var country: Country? = Country.COLOMBIA
    private var gender: PlayerGender? = PlayerGender.FEMALE
    private var dominantHand: PlayerDominantHand? = PlayerDominantHand.RIGHT
    private var backhand: PlayerBackhand? = PlayerBackhand.TWO_HANDED
    private var photo: Uri? = null
    private var favourite: Boolean = false
    private var isDeleted: Boolean = false

    fun withUid(value: Int) = apply { uid = value }
    fun withFirstName(value: String) = apply { firstName = value }
    fun withLastName(value: String) = apply { lastName = value }
    fun withBirthdate(value: LocalDate?) = apply { birthdate = value }
    fun withHeight(value: Float?) = apply { height = value }
    fun withWeight(value: Float?) = apply { weight = value }
    fun withCountry(value: Country?) = apply { country = value }
    fun withGender(value: PlayerGender?) = apply { gender = value }
    fun withDominantHand(value: PlayerDominantHand?) = apply { dominantHand = value }
    fun withBackhand(value: PlayerBackhand?) = apply { backhand = value }
    fun withPhoto(value: Uri?) = apply { photo = value }
    fun withFavourite(value: Boolean) = apply { favourite = value }
    fun withIsDeleted(value: Boolean) = apply { isDeleted = value }

    fun build(): Player = Player(
        uid = uid,
        firstName = firstName,
        lastName = lastName,
        birthdate = birthdate,
        height = height,
        weight = weight,
        country = country,
        gender = gender,
        dominantHand = dominantHand,
        backhand = backhand,
        photo = photo,
        favourite = favourite,
        isDeleted = isDeleted,
    )
}
