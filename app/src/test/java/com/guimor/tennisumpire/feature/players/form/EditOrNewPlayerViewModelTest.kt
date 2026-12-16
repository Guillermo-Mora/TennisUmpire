package com.guimor.tennisumpire.feature.players.form

import android.net.Uri
import androidx.datastore.preferences.core.preferencesOf
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.data.file.FakePhotoStore
import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.data.preferences.PreferencesDataStoreKeys
import com.guimor.tennisumpire.data.preferences.UserPreferencesRepository
import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.domain.model.preferences.Height
import com.guimor.tennisumpire.domain.model.preferences.Weight
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.validation.ValidationError
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.fakes.FakePreferencesDataStore
import com.guimor.tennisumpire.testing.recording.EffectRecorder
import com.guimor.tennisumpire.testing.recording.UiMessageRecorder
import com.guimor.tennisumpire.testing.rules.MainDispatcherRule
import com.guimor.tennisumpire.ui.message.UiMessageManager
import com.guimor.tennisumpire.ui.message.UiMessageType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class EditOrNewPlayerViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun TestScope.preferencesRepository(
        heightFormat: Height = Height.METERS,
        weightFormat: Weight = Weight.KILOGRAMS,
    ) = UserPreferencesRepository(
        dataStore = FakePreferencesDataStore(
            preferencesOf(
                PreferencesDataStoreKeys.HEIGHT_FORMAT to heightFormat.name,
                PreferencesDataStoreKeys.WEIGHT_FORMAT to weightFormat.name,
            )
        ),
        appScope = backgroundScope,
    )

    private fun TestScope.createViewModel(
        repository: FakePlayerRepository = FakePlayerRepository(),
        photoStore: FakePhotoStore = FakePhotoStore(),
        messageManager: UiMessageManager = UiMessageManager(),
        preferencesRepository: UserPreferencesRepository = preferencesRepository(),
        locale: Locale = Locale.US,
        playerUid: Int? = null,
        duplicateFromUid: Int? = null,
        duplicateNameFormat: String = "%1\$s (copy)",
    ) = EditOrNewPlayerViewModel(
        playerRepository = repository,
        photoStore = photoStore,
        uiMessageManager = messageManager,
        userPreferencesRepository = preferencesRepository,
        locale = locale,
        playerUid = playerUid,
        duplicateFromUid = duplicateFromUid,
        duplicateNameFormat = duplicateNameFormat,
    )

    @Test
    fun `initial state is empty`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = createViewModel()

        assertEquals(EditOrNewPlayerUiState(), viewModel.uiState.value)
        assertEquals(false, viewModel.uiState.value.isEditing)
    }

    @Test
    fun `initial state exposes the configured measurement formats`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel(
                preferencesRepository = preferencesRepository(
                    heightFormat = Height.FEET,
                    weightFormat = Weight.POUNDS,
                )
            )
            advanceUntilIdle()

            assertEquals(Height.FEET, viewModel.uiState.value.heightFormat)
            assertEquals(Weight.POUNDS, viewModel.uiState.value.weightFormat)
        }

    @Test
    fun `first and last name events update the state and clear errors`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("García"))

            assertEquals("Ana", viewModel.uiState.value.playerFirstName.value)
            assertEquals("García", viewModel.uiState.value.playerLastName.value)
            assertNull(viewModel.uiState.value.playerFirstName.error)
            assertNull(viewModel.uiState.value.playerLastName.error)
        }

    @Test
    fun `birthdate country gender dominant hand and backhand events update the state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val birthdate = LocalDate.of(1990, 1, 2)

            viewModel.onEvent(PlayerFormEvent.BirthdateChanged(birthdate))
            viewModel.onEvent(PlayerFormEvent.CountryChanged(Country.SPAIN))
            viewModel.onEvent(PlayerFormEvent.GenderChanged(PlayerGender.FEMALE))
            viewModel.onEvent(PlayerFormEvent.DominantHandChanged(PlayerDominantHand.RIGHT))
            viewModel.onEvent(PlayerFormEvent.BackhandChanged(PlayerBackhand.TWO_HANDED))

            assertEquals(birthdate, viewModel.uiState.value.playerBirthdate.value)
            assertEquals(Country.SPAIN, viewModel.uiState.value.playerCountry)
            assertEquals(PlayerGender.FEMALE, viewModel.uiState.value.playerGender)
            assertEquals(PlayerDominantHand.RIGHT, viewModel.uiState.value.playerDominantHand)
            assertEquals(PlayerBackhand.TWO_HANDED, viewModel.uiState.value.playerBackhand)
        }

    @Test
    fun `height and weight events update the state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(PlayerFormEvent.HeightChanged("183"))
            viewModel.onEvent(PlayerFormEvent.WeightChanged("72,5"))

            assertEquals("183", viewModel.uiState.value.playerHeight.value)
            assertEquals("72,5", viewModel.uiState.value.playerWeight.value)
        }

    @Test
    fun `photo event updates the state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val uri = Uri.parse("content://test/photo")

            viewModel.onEvent(PlayerFormEvent.PhotoChanged(uri))

            assertEquals(uri, viewModel.uiState.value.playerPhotoUri)
        }

    @Test
    fun `selecting the same segmented option again clears it`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(PlayerFormEvent.GenderChanged(PlayerGender.FEMALE))
            viewModel.onEvent(PlayerFormEvent.GenderChanged(PlayerGender.FEMALE))
            viewModel.onEvent(PlayerFormEvent.DominantHandChanged(PlayerDominantHand.LEFT))
            viewModel.onEvent(PlayerFormEvent.DominantHandChanged(PlayerDominantHand.LEFT))
            viewModel.onEvent(PlayerFormEvent.BackhandChanged(PlayerBackhand.ONE_HANDED))
            viewModel.onEvent(PlayerFormEvent.BackhandChanged(PlayerBackhand.ONE_HANDED))

            assertNull(viewModel.uiState.value.playerGender)
            assertNull(viewModel.uiState.value.playerDominantHand)
            assertNull(viewModel.uiState.value.playerBackhand)
        }

    @Test
    fun `blank first name is validated after the virtual debounce`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged(""))

            advanceTimeBy(1_250)
            runCurrent()

            assertEquals(
                ValidationError.IS_REQUIRED,
                viewModel.uiState.value.playerFirstName.error
            )
        }

    @Test
    fun `invalid height is validated after the virtual debounce`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(PlayerFormEvent.HeightChanged("-1"))

            advanceTimeBy(1_250)
            runCurrent()

            assertEquals(
                ValidationError.INVALID_NUMBER,
                viewModel.uiState.value.playerHeight.error
            )
        }

    @Test
    fun `save without required fields exposes the first invalid field and does not write`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository()
            val viewModel = createViewModel(repository = repository)

            viewModel.onEvent(PlayerFormEvent.OnSave)

            val state = viewModel.uiState.value
            assertEquals(EditOrNewPlayerRequestableFieldIDs.FIRST_NAME, state.firstInvalidField)
            assertEquals(1, state.saveAttempt)
            assertEquals(ValidationError.IS_REQUIRED, state.playerFirstName.error)
            assertEquals(2, repository.players.size)
        }

    @Test
    fun `repeated invalid save increments the save attempt and keeps the field`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(PlayerFormEvent.OnSave)
            viewModel.onEvent(PlayerFormEvent.OnSave)

            assertEquals(2, viewModel.uiState.value.saveAttempt)
            assertEquals(
                EditOrNewPlayerRequestableFieldIDs.FIRST_NAME,
                viewModel.uiState.value.firstInvalidField
            )
        }

    @Test
    fun `save exposes the first invalid field in form order`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            assertEquals(
                EditOrNewPlayerRequestableFieldIDs.LAST_NAME,
                viewModel.uiState.value.firstInvalidField
            )

            viewModel.onEvent(PlayerFormEvent.LastNameChanged("García"))
            viewModel.onEvent(PlayerFormEvent.HeightChanged("0"))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            assertEquals(
                EditOrNewPlayerRequestableFieldIDs.HEIGHT,
                viewModel.uiState.value.firstInvalidField
            )

            viewModel.onEvent(PlayerFormEvent.HeightChanged("183"))
            viewModel.onEvent(PlayerFormEvent.WeightChanged("-1"))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            assertEquals(
                EditOrNewPlayerRequestableFieldIDs.WEIGHT,
                viewModel.uiState.value.firstInvalidField
            )
        }

    @Test
    fun `save inserts a new player and emits a success message and NavigateBack`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository()
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("García"))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(3, repository.players.size)
            assertEquals("Ana", repository.players.last().firstName)
            assertEquals(null, viewModel.uiState.value.firstInvalidField)
            assertEquals(1, messages.messages.size)
            assertEquals(UiMessageType.SUCCESS, messages.messages.single().type)
            assertEquals(R.string.player_created, messages.messages.single().text.resourceId)
            assertEquals(listOf("A. García"), messages.messages.single().text.args)
            assertEquals(listOf(PlayerFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `photo is persisted on save and stored on the player`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository()
            val photoStore = FakePhotoStore()
            val viewModel = createViewModel(
                repository = repository,
                photoStore = photoStore,
            )
            val uri = Uri.parse("content://test/photo")

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("García"))
            viewModel.onEvent(PlayerFormEvent.PhotoChanged(uri))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()

            assertEquals(listOf(uri), photoStore.persistedPhotos)
            assertEquals(uri, repository.players.last().photo)
        }

    @Test
    fun `save edits an existing player and deletes the old photo`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val oldPhoto = Uri.parse("content://test/old-photo")
            val player = PlayerBuilder()
                .withUid(9)
                .withFirstName("Ned")
                .withLastName("Kelly")
                .withPhoto(oldPhoto)
                .build()
            val repository = FakePlayerRepository(players = listOf(player))
            val photoStore = FakePhotoStore()
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                photoStore = photoStore,
                messageManager = messageManager,
                playerUid = 9,
            )
            advanceUntilIdle()
            val messages = UiMessageRecorder(messageManager, backgroundScope)

            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(1, repository.players.size)
            assertEquals("Ned", repository.players.single().firstName)
            assertEquals(listOf(oldPhoto), photoStore.deletedPhotos)
            assertEquals(UiMessageType.SUCCESS, messages.messages.single().type)
            assertEquals(R.string.player_updated, messages.messages.single().text.resourceId)
        }

    @Test
    fun `repository failure shows an error message and does not navigate`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository()
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()
            repository.failNextInsert(OperationError.Unexpected())

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("García"))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(2, repository.players.size)
            assertEquals(1, messages.messages.size)
            assertEquals(UiMessageType.ERROR, messages.messages.single().type)
            assertEquals(R.string.unexpected_error, messages.messages.single().text.resourceId)
            assertFalse(viewModel.uiState.value.isSaving)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `a failed save re-enables saving for a later attempt`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository()
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            runCurrent()
            repository.failNextInsert(OperationError.Unexpected())

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("García"))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertFalse(viewModel.uiState.value.isSaving)
            assertEquals(2, repository.players.size)

            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(3, repository.players.size)
            assertEquals(2, messages.messages.size)
            assertEquals(UiMessageType.ERROR, messages.messages.first().type)
            assertEquals(UiMessageType.SUCCESS, messages.messages.last().type)
        }

    @Test
    fun `photo persistence failure stops the save and shows an error`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository()
            val photoStore = FakePhotoStore()
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                photoStore = photoStore,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()
            photoStore.failNextPersist()

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("García"))
            viewModel.onEvent(PlayerFormEvent.PhotoChanged(Uri.parse("content://test/photo")))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(2, repository.players.size)
            assertTrue(photoStore.persistedPhotos.isEmpty())
            assertEquals(1, messages.messages.size)
            assertEquals(UiMessageType.ERROR, messages.messages.single().type)
            assertEquals(
                R.string.file_doesn_t_exists,
                messages.messages.single().text.resourceId
            )
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `edit loads the player into the state`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder()
                .withUid(9)
                .withFirstName("Ned")
                .withLastName("Kelly")
                .withHeight(1.8f)
                .withWeight(75f)
                .withCountry(Country.SPAIN)
                .withGender(PlayerGender.MALE)
                .withDominantHand(PlayerDominantHand.LEFT)
                .withBackhand(PlayerBackhand.ONE_HANDED)
                .withFavourite(true)
                .build()
            val repository = FakePlayerRepository(players = listOf(player))

            val viewModel = createViewModel(repository = repository, playerUid = 9)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(true, state.isEditing)
            assertEquals("Ned", state.playerFirstName.value)
            assertEquals("Kelly", state.playerLastName.value)
            assertEquals(player.birthdate, state.playerBirthdate.value)
            assertEquals("1.8", state.playerHeight.value)
            assertEquals("75", state.playerWeight.value)
            assertEquals(Country.SPAIN, state.playerCountry)
            assertEquals(PlayerGender.MALE, state.playerGender)
            assertEquals(PlayerDominantHand.LEFT, state.playerDominantHand)
            assertEquals(PlayerBackhand.ONE_HANDED, state.playerBackhand)
            assertEquals(true, state.favourite)
        }

    @Test
    fun `edit formats imperial measurements`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder()
                .withUid(9)
                .withHeight(1.832f)
                .withWeight(75f)
                .build()
            val repository = FakePlayerRepository(players = listOf(player))
            val viewModel = createViewModel(
                repository = repository,
                preferencesRepository = preferencesRepository(
                    heightFormat = Height.FEET,
                    weightFormat = Weight.POUNDS,
                ),
                locale = Locale.US,
                playerUid = 9,
            )
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals("6.01", state.playerHeight.value)
            assertEquals("165.35", state.playerWeight.value)
        }

    @Test
    fun `edit formats metric measurements with the locale separator`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder()
                .withUid(9)
                .withHeight(1.85f)
                .withWeight(75.5f)
                .build()
            val repository = FakePlayerRepository(players = listOf(player))
            val viewModel = createViewModel(
                repository = repository,
                locale = Locale.forLanguageTag("es-ES"),
                playerUid = 9,
            )
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals("1,85", state.playerHeight.value)
            assertEquals("75,5", state.playerWeight.value)
        }

    @Test
    fun `save with metric preference stores meters and kilograms`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository()
            val viewModel = createViewModel(
                repository = repository,
                preferencesRepository = preferencesRepository(
                    heightFormat = Height.METERS,
                    weightFormat = Weight.KILOGRAMS,
                ),
            )
            advanceUntilIdle()

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("García"))
            viewModel.onEvent(PlayerFormEvent.HeightChanged("1.85"))
            viewModel.onEvent(PlayerFormEvent.WeightChanged("72,5"))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()

            val player = repository.players.last()
            assertEquals(1.85f, player.height!!, 0.0001f)
            assertEquals(72.5f, player.weight!!, 0.0001f)
        }

    @Test
    fun `save with imperial preference stores canonical units`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository()
            val viewModel = createViewModel(
                repository = repository,
                preferencesRepository = preferencesRepository(
                    heightFormat = Height.FEET,
                    weightFormat = Weight.POUNDS,
                ),
            )
            advanceUntilIdle()

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("García"))
            viewModel.onEvent(PlayerFormEvent.HeightChanged("6,01"))
            viewModel.onEvent(PlayerFormEvent.WeightChanged("125.23"))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()

            val player = repository.players.last()
            assertEquals(6.01 * 0.3048, player.height!!.toDouble(), 0.0001)
            assertEquals(125.23 * 0.45359237, player.weight!!.toDouble(), 0.0001)
        }

    @Test
    fun `initial state has the unsaved changes dialog closed`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
        }

    @Test
    fun `a clean back navigates without the dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            runCurrent()

            viewModel.onEvent(PlayerFormEvent.OnBackPressed)
            runCurrent()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
            assertEquals(listOf(PlayerFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `a dirty edit opens the dialog and suppresses navigation`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder()
                .withUid(9)
                .withFirstName("Ned")
                .withLastName("Kelly")
                .build()
            val repository = FakePlayerRepository(players = listOf(player))
            val viewModel = createViewModel(repository = repository, playerUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.OnBackPressed)
            runCurrent()

            assertTrue(viewModel.uiState.value.showUnsavedChangesDialog)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `reverting to the loaded value navigates immediately`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder()
                .withUid(9)
                .withFirstName("Ned")
                .withLastName("Kelly")
                .build()
            val repository = FakePlayerRepository(players = listOf(player))
            val viewModel = createViewModel(repository = repository, playerUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ned"))
            viewModel.onEvent(PlayerFormEvent.OnBackPressed)
            runCurrent()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
            assertEquals(listOf(PlayerFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `a dirty create opens the dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.OnBackPressed)
            runCurrent()

            assertTrue(viewModel.uiState.value.showUnsavedChangesDialog)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `dismissing the dialog keeps the values and emits no effect`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.OnBackPressed)
            viewModel.onEvent(PlayerFormEvent.OnUnsavedChangesDialogDismissed)
            runCurrent()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
            assertEquals("Ana", viewModel.uiState.value.playerFirstName.value)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `discarding changes navigates back without writing`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository()
            val viewModel = createViewModel(repository = repository)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.OnBackPressed)
            viewModel.onEvent(PlayerFormEvent.OnDiscardChanges)
            runCurrent()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
            assertEquals(2, repository.players.size)
            assertEquals(listOf(PlayerFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `discarding a new player does not persist the selected photo`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository()
            val photoStore = FakePhotoStore()
            val viewModel = createViewModel(
                repository = repository,
                photoStore = photoStore,
            )
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            val uri = Uri.parse("content://test/photo")

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.PhotoChanged(uri))
            viewModel.onEvent(PlayerFormEvent.OnBackPressed)
            viewModel.onEvent(PlayerFormEvent.OnDiscardChanges)
            runCurrent()

            assertTrue(photoStore.persistedPhotos.isEmpty())
            assertEquals(2, repository.players.size)
            assertEquals(listOf(PlayerFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `duplicate loads the player with a suffixed first name and no favourite`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val sourcePhoto = Uri.parse("content://test/source-photo")
            val birthdate = LocalDate.of(1990, 1, 2)
            val player = PlayerBuilder()
                .withUid(9)
                .withFirstName("Guillermo")
                .withLastName("Mora")
                .withBirthdate(birthdate)
                .withHeight(1.8f)
                .withWeight(75f)
                .withCountry(Country.SPAIN)
                .withGender(PlayerGender.MALE)
                .withDominantHand(PlayerDominantHand.LEFT)
                .withBackhand(PlayerBackhand.ONE_HANDED)
                .withPhoto(sourcePhoto)
                .withFavourite(true)
                .build()
            val repository = FakePlayerRepository(players = listOf(player))

            val viewModel = createViewModel(repository = repository, duplicateFromUid = 9)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state.isDuplicate)
            assertFalse(state.isEditing)
            assertEquals("Guillermo (copy)", state.playerFirstName.value)
            assertEquals("Mora", state.playerLastName.value)
            assertEquals(birthdate, state.playerBirthdate.value)
            assertEquals("1.8", state.playerHeight.value)
            assertEquals("75", state.playerWeight.value)
            assertEquals(Country.SPAIN, state.playerCountry)
            assertEquals(PlayerGender.MALE, state.playerGender)
            assertEquals(PlayerDominantHand.LEFT, state.playerDominantHand)
            assertEquals(PlayerBackhand.ONE_HANDED, state.playerBackhand)
            assertEquals(sourcePhoto, state.playerPhotoUri)
            assertNull(state.oldPlayerEditPhotoUri)
            assertFalse(state.favourite)
        }

    @Test
    fun `saving a duplicate inserts a new player and keeps the source photo`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val sourcePhoto = Uri.parse("content://test/source-photo")
            val player = PlayerBuilder()
                .withUid(9)
                .withFirstName("Guillermo")
                .withLastName("Mora")
                .withPhoto(sourcePhoto)
                .build()
            val repository = FakePlayerRepository(players = listOf(player))
            val photoStore = FakePhotoStore()
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                photoStore = photoStore,
                messageManager = messageManager,
                duplicateFromUid = 9,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(2, repository.players.size)
            val copy = repository.players.first { it.uid != 9 }
            assertEquals("Guillermo (copy)", copy.firstName)
            assertEquals("Mora", copy.lastName)
            assertFalse(copy.favourite)
            assertEquals(listOf(sourcePhoto), photoStore.persistedPhotos)
            assertTrue(photoStore.deletedPhotos.isEmpty())
            assertEquals(sourcePhoto, repository.players.first { it.uid == 9 }.photo)
            assertEquals(sourcePhoto, copy.photo)
            assertEquals(R.string.player_created, messages.messages.single().text.resourceId)
            assertEquals(listOf(PlayerFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `an untouched duplicate navigates back without the dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder().withUid(9).build()
            val repository = FakePlayerRepository(players = listOf(player))
            val viewModel = createViewModel(repository = repository, duplicateFromUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(PlayerFormEvent.OnBackPressed)
            runCurrent()

            assertFalse(viewModel.uiState.value.showUnsavedChangesDialog)
            assertEquals(listOf(PlayerFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `an edited duplicate opens the unsaved changes dialog`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder().withUid(9).build()
            val repository = FakePlayerRepository(players = listOf(player))
            val viewModel = createViewModel(repository = repository, duplicateFromUid = 9)
            advanceUntilIdle()
            val effects = EffectRecorder(viewModel.effects, backgroundScope)

            viewModel.onEvent(PlayerFormEvent.LastNameChanged("Other"))
            viewModel.onEvent(PlayerFormEvent.OnBackPressed)
            runCurrent()

            assertTrue(viewModel.uiState.value.showUnsavedChangesDialog)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `a duplicate player name opens the dialog and inserts nothing`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val existing = PlayerBuilder()
                .withUid(1)
                .withFirstName("Pablo")
                .withLastName("Mora")
                .build()
            val repository = FakePlayerRepository(players = listOf(existing))
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("pablo"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("MORA"))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(1, repository.players.size)
            assertTrue(viewModel.uiState.value.showDuplicateNameDialog)
            assertFalse(viewModel.uiState.value.isSaving)
            assertTrue(messages.messages.isEmpty())
        }

    @Test
    fun `cancelling the duplicate dialog saves nothing and keeps editing`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val existing = PlayerBuilder()
                .withUid(1)
                .withFirstName("Pablo")
                .withLastName("Mora")
                .build()
            val repository = FakePlayerRepository(players = listOf(existing))
            val viewModel = createViewModel(repository = repository)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Pablo"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("Mora"))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()
            viewModel.onEvent(PlayerFormEvent.OnDuplicateNameDialogDismissed)
            advanceUntilIdle()
            runCurrent()

            assertFalse(viewModel.uiState.value.showDuplicateNameDialog)
            assertFalse(viewModel.uiState.value.isSaving)
            assertEquals(1, repository.players.size)
            assertEquals("Pablo", viewModel.uiState.value.playerFirstName.value)
            assertTrue(effects.effects.isEmpty())
        }

    @Test
    fun `confirming the duplicate dialog saves without re-checking and navigates back`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val existing = PlayerBuilder()
                .withUid(1)
                .withFirstName("Pablo")
                .withLastName("Mora")
                .build()
            val repository = FakePlayerRepository(players = listOf(existing))
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Pablo"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("Mora"))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()
            viewModel.onEvent(PlayerFormEvent.OnDuplicateNameDialogConfirmed)
            advanceUntilIdle()
            runCurrent()

            assertEquals(2, repository.players.size)
            assertEquals("Pablo", repository.players.last().firstName)
            assertEquals("Mora", repository.players.last().lastName)
            assertFalse(viewModel.uiState.value.showDuplicateNameDialog)
            assertTrue(viewModel.uiState.value.isSaving)
            assertEquals(UiMessageType.SUCCESS, messages.messages.single().type)
            assertEquals(R.string.player_created, messages.messages.single().text.resourceId)
            assertEquals(listOf(PlayerFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `editing a player excludes itself from the duplicate check`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val player = PlayerBuilder()
                .withUid(9)
                .withFirstName("Ned")
                .withLastName("Kelly")
                .build()
            val repository = FakePlayerRepository(players = listOf(player))
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
                playerUid = 9,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(1, repository.players.size)
            assertFalse(viewModel.uiState.value.showDuplicateNameDialog)
            assertTrue(viewModel.uiState.value.isSaving)
            assertEquals(UiMessageType.SUCCESS, messages.messages.single().type)
            assertEquals(R.string.player_updated, messages.messages.single().text.resourceId)
            assertEquals(listOf(PlayerFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `new player name matches existing names case insensitively`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val existing = PlayerBuilder()
                .withUid(1)
                .withFirstName("Pablo")
                .withLastName("Mora")
                .build()
            val repository = FakePlayerRepository(players = listOf(existing))
            val viewModel = createViewModel(repository = repository)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("pablo"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("mora"))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertTrue(viewModel.uiState.value.showDuplicateNameDialog)
            assertEquals(1, repository.players.size)
        }

    @Test
    fun `rapid double save creates one player and one navigation`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val repository = FakePlayerRepository()
            val messageManager = UiMessageManager()
            val viewModel = createViewModel(
                repository = repository,
                messageManager = messageManager,
            )
            val messages = UiMessageRecorder(messageManager, backgroundScope)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("García"))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()

            assertEquals(3, repository.players.size)
            assertEquals(1, messages.messages.size)
            assertEquals(UiMessageType.SUCCESS, messages.messages.single().type)
            assertEquals(listOf(PlayerFormEffect.NavigateBack), effects.effects)
        }

    @Test
    fun `rapid double confirm creates one player`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val existing = PlayerBuilder()
                .withUid(1)
                .withFirstName("Pablo")
                .withLastName("Mora")
                .build()
            val repository = FakePlayerRepository(players = listOf(existing))
            val viewModel = createViewModel(repository = repository)
            val effects = EffectRecorder(viewModel.effects, backgroundScope)
            advanceUntilIdle()
            runCurrent()

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Pablo"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("Mora"))
            viewModel.onEvent(PlayerFormEvent.OnSave)
            advanceUntilIdle()
            runCurrent()
            viewModel.onEvent(PlayerFormEvent.OnDuplicateNameDialogConfirmed)
            viewModel.onEvent(PlayerFormEvent.OnDuplicateNameDialogConfirmed)
            advanceUntilIdle()
            runCurrent()

            assertEquals(2, repository.players.size)
            assertEquals(listOf(PlayerFormEffect.NavigateBack), effects.effects)
        }
}
