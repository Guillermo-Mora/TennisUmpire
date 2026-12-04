package com.guimor.tennisumpire.feature.players.form

import android.net.Uri
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.data.file.FakePhotoStore
import com.guimor.tennisumpire.data.local.player.FakePlayerRepository
import com.guimor.tennisumpire.domain.model.Country
import com.guimor.tennisumpire.domain.model.player.PlayerBackhand
import com.guimor.tennisumpire.domain.model.player.PlayerDominantHand
import com.guimor.tennisumpire.domain.model.player.PlayerGender
import com.guimor.tennisumpire.domain.operationresult.OperationError
import com.guimor.tennisumpire.domain.validation.ValidationError
import com.guimor.tennisumpire.testing.builders.PlayerBuilder
import com.guimor.tennisumpire.testing.recording.EffectRecorder
import com.guimor.tennisumpire.testing.recording.UiMessageRecorder
import com.guimor.tennisumpire.testing.rules.MainDispatcherRule
import com.guimor.tennisumpire.ui.effects.UiEffect
import com.guimor.tennisumpire.ui.message.UiMessageManager
import com.guimor.tennisumpire.ui.message.UiMessageType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class EditOrNewPlayerViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(
        repository: FakePlayerRepository = FakePlayerRepository(),
        photoStore: FakePhotoStore = FakePhotoStore(),
        messageManager: UiMessageManager = UiMessageManager(),
        playerUid: Int? = null,
    ) = EditOrNewPlayerViewModel(
        playerRepository = repository,
        photoStore = photoStore,
        uiMessageManager = messageManager,
        playerUid = playerUid,
    )

    @Test
    fun `initial state is empty`() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = createViewModel()

        assertEquals(EditOrNewPlayerUiState(), viewModel.uiState.value)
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
    fun `onSave returns FIRST_NAME when the required fields are empty`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            assertEquals(EditOrNewPlayerRequestableFieldIDs.FIRST_NAME, viewModel.onSave())
            assertEquals(
                ValidationError.IS_REQUIRED,
                viewModel.uiState.value.playerFirstName.error
            )
        }

    @Test
    fun `onSave returns the first invalid field in form order`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            assertEquals(EditOrNewPlayerRequestableFieldIDs.LAST_NAME, viewModel.onSave())

            viewModel.onEvent(PlayerFormEvent.LastNameChanged("García"))
            viewModel.onEvent(PlayerFormEvent.HeightChanged("0"))
            assertEquals(EditOrNewPlayerRequestableFieldIDs.HEIGHT, viewModel.onSave())

            viewModel.onEvent(PlayerFormEvent.HeightChanged("183"))
            viewModel.onEvent(PlayerFormEvent.WeightChanged("-1"))
            assertEquals(EditOrNewPlayerRequestableFieldIDs.WEIGHT, viewModel.onSave())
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
            assertNull(viewModel.onSave())
            advanceUntilIdle()
            runCurrent()

            assertEquals(3, repository.players.size)
            assertEquals("Ana", repository.players.last().firstName)
            assertEquals(1, messages.messages.size)
            assertEquals(UiMessageType.SUCCESS, messages.messages.single().type)
            assertEquals(R.string.player_created, messages.messages.single().text.resourceId)
            assertEquals(listOf("A. García"), messages.messages.single().text.args)
            assertEquals(listOf(UiEffect.NavigateBack), effects.effects)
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
            assertNull(viewModel.onSave())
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

            assertNull(viewModel.onSave())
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
            repository.failNextInsert(OperationError.AlreadyExists)

            viewModel.onEvent(PlayerFormEvent.FirstNameChanged("Ana"))
            viewModel.onEvent(PlayerFormEvent.LastNameChanged("García"))
            assertNull(viewModel.onSave())
            advanceUntilIdle()
            runCurrent()

            assertEquals(2, repository.players.size)
            assertEquals(1, messages.messages.size)
            assertEquals(UiMessageType.ERROR, messages.messages.single().type)
            assertEquals(R.string.player_already_exists, messages.messages.single().text.resourceId)
            assertTrue(effects.effects.isEmpty())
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
            assertNull(viewModel.onSave())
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
                .withHeight(180f)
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
            assertEquals("Ned", state.playerFirstName.value)
            assertEquals("Kelly", state.playerLastName.value)
            assertEquals(player.birthdate, state.playerBirthdate.value)
            assertEquals("180.0", state.playerHeight.value)
            assertEquals("75.0", state.playerWeight.value)
            assertEquals(Country.SPAIN, state.playerCountry)
            assertEquals(PlayerGender.MALE, state.playerGender)
            assertEquals(PlayerDominantHand.LEFT, state.playerDominantHand)
            assertEquals(PlayerBackhand.ONE_HANDED, state.playerBackhand)
            assertEquals(true, state.favourite)
        }
}
