# Improve Chart with Red/Green colors and Telegram-like Animation

This plan involves upgrading the existing chart implementation to support multi-colored segments (Red for Expenses, Green for Income) and adding a smooth animation similar to Telegram's financial charts.

## User Review Required

> [!IMPORTANT]
> The chart will now show both Income and Expense categories together to satisfy the "Red for expense, Green for income" requirement.
> The animation will sweep the segments into view when the screen is opened.

## Proposed Changes

### UI Components

#### [MODIFY] [PieChart.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/ui/stats/PieChart.kt)
- Enhance `PieChart` to support a donut style (using `Stroke`).
- Add an animation using `Animatable` to sweep the segments.
- Update `PieChartData` if necessary (it already has color).

#### [MODIFY] [StatsScreen.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/ui/stats/StatsScreen.kt)
- Replace the simple `DonutChart` with the enhanced `PieChart`.
- Ensure it displays both income and expense data.
- Use the specified colors (Red: `0xFFBA1A1A`, Green: `0xFF2E7D32`).

### Data Layer

#### [MODIFY] [StatsContract.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/ui/stats/StatsContract.kt)
- Add a `type` field to `CategoryStat` (Income or Expense) or simply add a `color` field.
- Add `totalBalance` or similar if needed for the center text.

#### [MODIFY] [StatsViewModel.kt](file:///home/amirparsa/AmirParsa/dev/StudioProj/HesabYar/app/src/main/java/com/example/hesabyar/ui/stats/StatsViewModel.kt)
- Update `loadStats` to include income categories in the `categoryBreakdown`.
- Assign colors based on transaction type.

## Verification Plan

### Automated Tests
- N/A (UI focused change)

### Manual Verification
1. Open the Statistics screen.
2. Verify that the chart animates smoothly (sweeping from the top).
3. Verify that income segments are Green and expense segments are Red.
4. Verify that the category list below the chart also reflects these colors.
