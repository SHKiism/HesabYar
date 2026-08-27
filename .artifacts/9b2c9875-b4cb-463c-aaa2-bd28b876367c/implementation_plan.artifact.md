# Implementation Plan - Completing Missing Functionalities

This plan outlines the steps to implement missing features such as transaction editing, menu actions in History, and button functionalities in Profile and Scaffold.

## User Review Required

> [!IMPORTANT]
> The "Add Transaction" screen will be unified with "Edit Transaction". Navigation will now pass an optional `transactionId`.
> For the Scaffold menu button, since no Drawer is currently implemented, I will add a placeholder Snackbar or a simple callback for now.

## Proposed Changes

### Navigation

#### [MODIFY] [NavGraph.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/ui/navigation/NavGraph.kt)
- Update `AddTransactionRoute` to `data class AddTransactionRoute(val transactionId: Long? = null)`.
- Pass `transactionId` to `AddTransactionViewModel` in the `AddTransactionRoute` composable.
- Implement `onEdit` in `TransactionDetailRoute` to navigate to `AddTransactionRoute(transactionId)`.

### Transaction Edit Functionality

#### [MODIFY] [AddTransactionContract.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/ui/transaction/AddTransactionContract.kt)
- Add `LoadTransaction(id: Long)` to `Intent`.
- Add `transactionId: Long?` to `State`.

#### [MODIFY] [AddTransactionViewModel.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/ui/transaction/AddTransactionViewModel.kt)
- Use `SavedStateHandle` to retrieve `transactionId` from navigation.
- If `transactionId` is present, load the transaction data into the state.
- Update `saveTransaction` to call `financeRepository.updateTransaction` if editing an existing one.

#### [MODIFY] [AddTransactionScreen.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/ui/transaction/AddTransactionScreen.kt)
- Change TopAppBar title dynamically based on whether it's "New Entry" or "Edit Entry".

### History Screen Enhancements

#### [MODIFY] [HistoryContract.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/ui/history/HistoryContract.kt)
- Add `DeleteTransaction(id: Long)` to `Intent`.

#### [MODIFY] [HistoryViewModel.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/ui/history/HistoryViewModel.kt)
- Implement `deleteTransaction(id: Long)` logic.

#### [MODIFY] [HistoryScreen.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/ui/history/HistoryScreen.kt)
- Implement a `DropdownMenu` for the "More" button in `TransactionHistoryListItem`.
- Add "Edit" (navigates to edit screen) and "Delete" (calls ViewModel) actions.

### Profile & UI Components

#### [MODIFY] [ProfileScreen.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/ui/profile/ProfileScreen.kt)
- Connect `onAddTransactionClick` in `MainScaffold` to navigation.
- Add a placeholder action (e.g., Snackbar) for the "Edit Profile" button.

#### [MODIFY] [MainScaffold.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/ui/components/MainScaffold.kt)
- Allow passing a callback for the `navigationIcon` (Menu button) to make it functional (e.g., showing a message).

## Verification Plan

### Automated Tests
- I will run existing tests if any, but focus on verifying the build after changes.

### Manual Verification
1.  **Edit Transaction:**
    - Navigate to transaction details.
    - Click "Edit".
    - Verify fields are pre-filled.
    - Change a value and save.
    - Verify the transaction is updated in the list.
2.  **History Menu:**
    - Open history screen.
    - Click the three dots on a transaction.
    - Test "Edit" (should navigate to edit screen).
    - Test "Delete" (should remove from list).
3.  **Profile Actions:**
    - Click the FAB/Add button in Profile.
    - Verify it navigates to "Add Transaction".
