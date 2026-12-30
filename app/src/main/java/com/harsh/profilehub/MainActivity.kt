package com.harsh.profilehub

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.harsh.profilehub.data.remote.RetrofitClient
import com.harsh.profilehub.data.repository.UserRepository
import com.harsh.profilehub.databinding.ActivityMainBinding
import com.harsh.profilehub.ui.adapter.UserAdapter
import com.harsh.profilehub.ui.home.UserUiState
import com.harsh.profilehub.ui.home.UserViewModel
import com.harsh.profilehub.ui.home.UserViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val userAdapter = UserAdapter()

    private var errorSnackbar: Snackbar? = null

    private val viewModel: UserViewModel by viewModels {
        UserViewModelFactory(
            UserRepository(RetrofitClient.api)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWindowInsets()
        setupRecyclerView()
        setupRefresh()
        observeUiState()
    }

    private fun setupWindowInsets() {

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }
    }

    private fun setupRecyclerView() {

        val layoutManager = LinearLayoutManager(this)

        binding.rvUsers.apply {

            this.layoutManager = layoutManager
            adapter = userAdapter

            addOnScrollListener(
                object : RecyclerView.OnScrollListener() {

                    override fun onScrolled(
                        recyclerView: RecyclerView,
                        dx: Int,
                        dy: Int
                    ) {
                        super.onScrolled(recyclerView, dx, dy)

                        if (dy <= 0) return

                        val totalItems = layoutManager.itemCount

                        val lastVisibleItem =
                            layoutManager.findLastVisibleItemPosition()

                        if (totalItems > 0 &&
                            lastVisibleItem >= totalItems - 2
                        ) {
                            viewModel.loadNextPage()
                        }
                    }
                }
            )
        }
    }

    private fun setupRefresh() {

        binding.swipeRefresh.setColorSchemeColors(
            android.graphics.Color.parseColor("#0066FF")
        )

        binding.swipeRefresh.setOnRefreshListener {

            viewModel.refreshUsers()

            binding.swipeRefresh.isRefreshing =
                viewModel.uiState.value.isRefreshing
        }

        binding.btnRetry.setOnClickListener {
            viewModel.refreshUsers()
        }
    }

    private fun observeUiState() {

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.uiState.collect { state ->
                    renderUi(state)
                }
            }
        }
    }

    private fun renderUi(state: UserUiState) {

        userAdapter.submitList(state.users) {

            binding.rvUsers.post {
                checkScrollableContent()
            }
        }

        binding.initialProgress.isVisible = state.isLoading

        binding.swipeRefresh.isRefreshing = state.isRefreshing

        binding.paginationLayout.isVisible = state.isPaginating

        binding.tvPage.isVisible = state.totalPages > 0

        binding.tvPage.text = getString(
            R.string.page_format,
            state.currentPage,
            state.totalPages
        )

        binding.tvCompleted.isVisible =
            state.isLastPage && state.users.isNotEmpty()

        binding.tvCompleted.text = getString(
            R.string.all_users_loaded,
            state.totalUsers
        )

        handleError(state)
    }

    private fun checkScrollableContent() {

        val state = viewModel.uiState.value

        if (state.users.isNotEmpty() &&
            !state.isLastPage &&
            !state.isLoading &&
            !state.isRefreshing &&
            !state.isPaginating &&
            state.error == null &&
            !binding.rvUsers.canScrollVertically(1) &&
            !binding.rvUsers.canScrollVertically(-1)
        ) {
            viewModel.loadNextPage()
        }
    }

    private fun handleError(state: UserUiState) {

        val showFullScreenError =
            state.error != null && state.users.isEmpty()

        val showEmptyState =
            state.users.isEmpty() &&
                    state.isLastPage &&
                    !state.isLoading &&
                    !state.isRefreshing &&
                    state.error == null

        binding.errorLayout.isVisible =
            showFullScreenError || showEmptyState

        binding.tvError.text =
            state.error ?: getString(R.string.no_users)

        if (state.error != null && state.users.isNotEmpty()) {

            if (errorSnackbar == null) {

                errorSnackbar = Snackbar.make(
                    binding.root,
                    state.error,
                    Snackbar.LENGTH_INDEFINITE
                ).setAction(getString(R.string.retry)) {

                    if (viewModel.uiState.value.isLastPage) {
                        viewModel.refreshUsers()
                    } else {
                        viewModel.loadNextPage()
                    }
                }

                errorSnackbar?.show()
            }

        } else {

            errorSnackbar?.dismiss()
            errorSnackbar = null
        }
    }
}