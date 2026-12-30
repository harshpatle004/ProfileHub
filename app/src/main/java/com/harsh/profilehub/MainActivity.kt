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

    private var displayedPage = 0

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
        setupListeners()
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

        binding.rvUsers.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = userAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupListeners() {

        binding.btnPrevious.setOnClickListener {
            viewModel.loadPreviousPage()
        }

        binding.btnNext.setOnClickListener {
            viewModel.loadNextPage()
        }

        binding.swipeRefresh.setColorSchemeColors(
            android.graphics.Color.parseColor("#0066FF")
        )

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshUsers()

            binding.swipeRefresh.isRefreshing =
                viewModel.uiState.value.isRefreshing
        }

        binding.btnRetry.setOnClickListener {
            viewModel.retry()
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

        val isBusy =
            state.isLoading ||
                    state.isRefreshing ||
                    state.isPaginating

        val showProgress =
            state.isLoading || state.isPaginating

        val pageChanged = displayedPage != state.currentPage

        displayedPage = state.currentPage

        userAdapter.submitList(state.users) {

            if (pageChanged) {
                binding.rvUsers.scrollToPosition(0)
            }
        }

        // Loading indicators

        binding.initialProgress.isVisible = showProgress

        binding.swipeRefresh.isRefreshing = state.isRefreshing

        binding.swipeRefresh.isEnabled =
            !state.isLoading && !state.isPaginating

        binding.rvUsers.isVisible =
            !showProgress && state.users.isNotEmpty()

        // Pagination controls

        binding.paginationLayout.isVisible =
            state.totalPages > 0

        binding.btnPrevious.isEnabled =
            !isBusy && state.currentPage > 1

        binding.btnNext.isEnabled =
            !isBusy &&
                    state.currentPage > 0 &&
                    state.currentPage < state.totalPages

        binding.tvPage.text = getString(
            R.string.page_format,
            state.currentPage,
            state.totalPages
        )

        // Error handling

        handleError(state, isBusy)
    }

    private fun handleError(
        state: UserUiState,
        isBusy: Boolean
    ) {

        val error = state.error

        val showFullError =
            !isBusy &&
                    error != null &&
                    state.users.isEmpty()

        val showEmptyState =
            !isBusy &&
                    error == null &&
                    state.currentPage > 0 &&
                    state.users.isEmpty()

        binding.errorLayout.isVisible =
            showFullError || showEmptyState

        if (showFullError) {

            binding.tvError.text = error
            binding.btnRetry.isVisible = true

        } else if (showEmptyState) {

            binding.tvError.text = getString(R.string.no_users)
            binding.btnRetry.isVisible = false
        }

        if (error == null || isBusy) {

            errorSnackbar?.dismiss()
            errorSnackbar = null

        } else if (state.users.isNotEmpty()) {

            if (errorSnackbar?.isShown != true) {

                errorSnackbar = Snackbar.make(
                    binding.root,
                    error,
                    Snackbar.LENGTH_INDEFINITE
                ).setAction(R.string.retry) {
                    viewModel.retry()
                }.setAnchorView(binding.paginationLayout)

                errorSnackbar?.show()
            }
        }
    }
}