package dev.halim.shelfdroid.core.data.screen.listeningsession

import dev.halim.core.network.response.SessionsResponse
import dev.halim.shelfdroid.core.data.GenericState
import dev.halim.shelfdroid.core.data.mapper.SessionMapper
import dev.halim.shelfdroid.core.data.screen.listeningsession.ListeningSessionUiState.PageInfo
import dev.halim.shelfdroid.core.data.screen.listeningsession.ListeningSessionUiState.User
import dev.halim.shelfdroid.core.data.screen.listeningsession.ListeningSessionUiState.User.Companion.ALL_USER
import dev.halim.shelfdroid.core.data.screen.listeningsession.ListeningSessionUiState.UserAndCountFilter
import dev.halim.shelfdroid.core.database.UserEntity
import javax.inject.Inject

class ListeningSessionMapper @Inject constructor(private val sessionMapper: SessionMapper) {

  fun combine(
    response: SessionsResponse,
    users: List<User>,
    userId: String?,
  ): ListeningSessionUiState {
    val pageInfo = pageInfo(response)
    val selectedUser = users.firstOrNull { it.id == userId } ?: ALL_USER
    val userAndCountFilter = UserAndCountFilter(selectedUser = selectedUser, users = users)
    val sessions = sessionMapper.sessions(response.sessions)

    return ListeningSessionUiState(
      state = GenericState.Success,
      apiState = ListeningSessionApiState.Idle,
      sessions = sessions,
      pageInfo = pageInfo,
      userAndCountFilter = userAndCountFilter,
    )
  }

  fun map(response: SessionsResponse, users: List<UserEntity>): ListeningSessionUiState {
    val sessionUsers = users.filter { it.id.isNotBlank() }.map { User(it.id, it.username) }
    return combine(response, listOf(ALL_USER) + sessionUsers, userId = null)
  }

  private fun pageInfo(response: SessionsResponse): PageInfo {
    return PageInfo(
      total = response.total,
      numPages = response.numPages,
      page = response.page,
      inputPage = response.page + 1,
    )
  }
}
