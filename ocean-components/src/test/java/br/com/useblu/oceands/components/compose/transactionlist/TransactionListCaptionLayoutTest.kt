package br.com.useblu.oceands.components.compose.transactionlist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.useblu.oceands.components.compose.AmountType
import br.com.useblu.oceands.components.compose.ContentListStyle
import br.com.useblu.oceands.components.compose.list.OceanTransactionListExpandable
import br.com.useblu.oceands.ui.compose.OceanColors
import br.com.useblu.oceands.ui.compose.OceanSpacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** `captionLayout` of the Read Only and of the Expandable parent (MR-1138). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TransactionListCaptionLayoutTest {

    @get:Rule val composeTestRule = createComposeRule()

    private val code = "a3f1c9e2-7b4d-4e8a-9c21-5d6f0b8e1a27"

    /** A code with no spaces nor hyphens, longer than two lines of a 360dp row. */
    private val longCode = "a3f1c9e27b4d4e8a9c215d6f0b8e1a27".repeat(4)

    private val content = ContentListStyle.Inverted(title = "Parcela 1 de 3", description = "Vence em 15/01/2027", caption = code)
    private val amount = Samples.amount // value + tag "Label" + additional data

    private var spacing = Spacing()

    private data class Spacing(
        val xxxs: Dp = 0.dp,
        val xxs: Dp = 0.dp,
        val xxsExtra: Dp = 0.dp,
        val xs: Dp = 0.dp,
        val darkDown: Color = Color.Unspecified,
        val darkUp: Color = Color.Unspecified
    )

    private fun render(item: @Composable () -> Unit) {
        composeTestRule.setContent {
            spacing = Spacing(
                OceanSpacing.xxxs,
                OceanSpacing.xxs,
                OceanSpacing.xxsExtra,
                OceanSpacing.xs,
                OceanColors.interfaceDarkDown,
                OceanColors.interfaceDarkUp
            )
            Column(modifier = Modifier.width(ROW_WIDTH).testTag(CONTAINER)) { item() }
        }
    }

    private fun node(text: String) = composeTestRule.onNodeWithText(text, useUnmergedTree = true)

    private fun layout(text: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        node(text).fetchSemanticsNode().config.getOrNull(SemanticsActions.GetTextLayoutResult)
            ?.action?.invoke(results)
        return results.first()
    }

    private fun SemanticsNodeInteraction.bounds() = getUnclippedBoundsInRoot()

    private fun assertDp(message: String, expected: Dp, actual: Dp) =
        assertTrue("$message: expected $expected, was $actual", kotlin.math.abs((expected - actual).value) < TOLERANCE.value)

    private fun assertWhole(text: String, minLines: Int) {
        val result = layout(text)
        assertEquals(Int.MAX_VALUE, result.layoutInput.maxLines)
        assertEquals(TextOverflow.Clip, result.layoutInput.overflow)
        assertFalse("caption is not cut", result.hasVisualOverflow)
        assertTrue("caption wraps (${result.lineCount} lines)", result.lineCount >= minLines)
        (0 until result.lineCount).forEach { assertFalse("line $it has no ellipsis", result.isLineEllipsized(it)) }
    }

    /** The caption is in its own row (below the value) and not limited: guards against a vacuous pass. */
    private fun assertInOwnRow(text: String, value: String = "R$ 0,00") {
        assertEquals(Int.MAX_VALUE, layout(text).layoutInput.maxLines)
        assertTrue("caption below the value", node(text).bounds().top >= node(value).bounds().bottom)
    }

    @Test
    fun inlineIsTheDefaultAndKeepsTheCaptionInTheTextColumn() {
        render {
            OceanTransactionListReadOnly(content = content.copy(caption = longCode), amount = amount)
            OceanTransactionListReadOnly(
                content = content.copy(caption = longCode, title = "Explicit"),
                amount = amount,
                captionLayout = TransactionListCaptionLayout.Inline
            )
        }

        val captions = composeTestRule.onAllNodesWithText(longCode, useUnmergedTree = true).fetchSemanticsNodes()
        val amounts = composeTestRule.onAllNodesWithTag(TransactionListTestTags.AMOUNT, useUnmergedTree = true)
            .fetchSemanticsNodes()
        assertEquals(2, captions.size)
        captions.forEachIndexed { index, captionNode ->
            val results = mutableListOf<TextLayoutResult>()
            captionNode.config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
            assertEquals(2, results.first().layoutInput.maxLines)
            assertEquals(TextOverflow.Ellipsis, results.first().layoutInput.overflow)
            assertTrue(results.first().isLineEllipsized(1))
            // Still beside the value: ends before the Amount column starts.
            assertTrue(captionNode.boundsInRoot.right <= amounts[index].boundsInRoot.left)
        }
        assertEquals(2, composeTestRule.onAllNodesWithText("Label", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(2, composeTestRule.onAllNodesWithText("Additional data", useUnmergedTree = true).fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag(TransactionListTestTags.FULL_WIDTH_CAPTION, useUnmergedTree = true)
            .assertDoesNotExist()
    }

    @Test
    fun fullWidthShowsTheWholeCaptionWrappingEvenWithoutSpaces() {
        render {
            OceanTransactionListReadOnly(
                content = content.copy(caption = longCode),
                amount = amount,
                captionLayout = TransactionListCaptionLayout.FullWidth
            )
        }

        assertWhole(longCode, minLines = 3)
    }

    @Test
    fun fullWidthCaptionGoesBelowTheMainRowToTheEndMargin() {
        render {
            OceanTransactionListReadOnly(
                content = content,
                amount = amount,
                showDivider = false,
                captionLayout = TransactionListCaptionLayout.FullWidth
            )
        }

        val caption = node(code).bounds()
        val description = node("Vence em 15/01/2027").bounds()
        val value = node("R$ 0,00").bounds()
        val row = composeTestRule.onNodeWithTag(CONTAINER).bounds()

        assertTrue("caption below the value", caption.top >= value.bottom)
        assertDp("4 between the main row and the caption", spacing.xxxs, caption.top - description.bottom)
        assertDp("caption runs to the end margin", row.right - spacing.xs, caption.right)
        assertDp("16 below the caption", spacing.xs, row.bottom - caption.bottom)
        assertWhole(code, minLines = 1)
    }

    @Test
    fun fullWidthCompactHas8BelowTheCaption() {
        render {
            OceanTransactionListReadOnly(
                content = content,
                amount = amount,
                showDivider = false,
                density = TransactionListDensity.Compact,
                captionLayout = TransactionListCaptionLayout.FullWidth
            )
        }

        val caption = node(code).bounds()
        val row = composeTestRule.onNodeWithTag(CONTAINER).bounds()
        assertInOwnRow(code)
        assertDp("8 below the caption", spacing.xxs, row.bottom - caption.bottom)
        assertDp("4 above the caption", spacing.xxxs, caption.top - node("Vence em 15/01/2027").bounds().bottom)
    }

    @Test
    fun fullWidthCaptionStartsAtTheMarginWithoutIcon() {
        render {
            OceanTransactionListReadOnly(
                content = content,
                amount = amount,
                captionLayout = TransactionListCaptionLayout.FullWidth
            )
        }

        assertInOwnRow(code)
        assertDp("caption at the margin", spacing.xs, node(code).bounds().left)
        assertDp("aligned with the title", node("Parcela 1 de 3").bounds().left, node(code).bounds().left)
    }

    @Test
    fun fullWidthCaptionIsAlignedWithTheTextWithIcon() {
        render {
            OceanTransactionListReadOnly(
                content = content,
                amount = amount,
                icon = Samples.icon,
                captionLayout = TransactionListCaptionLayout.FullWidth
            )
        }

        val iconRight = composeTestRule.onNodeWithTag(TransactionListTestTags.LEADING_ICON, useUnmergedTree = true)
            .bounds().right
        assertInOwnRow(code)
        assertDp("after the icon and the 12 gap", iconRight + spacing.xxsExtra, node(code).bounds().left)
        assertDp("aligned with the title", node("Parcela 1 de 3").bounds().left, node(code).bounds().left)
    }

    @Test
    fun fullWidthDrawsOnlyTheValueEvenWithTagAndAdditionalData() {
        render {
            OceanTransactionListReadOnly(
                content = content,
                amount = amount.copy(type = AmountType.Negative),
                captionLayout = TransactionListCaptionLayout.FullWidth
            )
            OceanTransactionListExpandable(
                content = content.copy(title = "Parent"),
                amount = amount.copy(amount = "R$ 9,99"),
                captionLayout = TransactionListCaptionLayout.FullWidth
            )
        }

        node("- R$ 0,00").assertIsDisplayed()
        node("R$ 9,99").assertIsDisplayed()
        node("Label").assertDoesNotExist()
        node("Additional data").assertDoesNotExist()
    }

    @Test
    fun fullWidthWithBlankCaptionStillDrawsOnlyTheValue() {
        render {
            OceanTransactionListReadOnly(
                content = content.copy(caption = ""),
                amount = amount,
                captionLayout = TransactionListCaptionLayout.FullWidth
            )
        }

        node("R$ 0,00").assertIsDisplayed()
        node("Label").assertDoesNotExist()
        node("Additional data").assertDoesNotExist()
        composeTestRule.onNodeWithTag(TransactionListTestTags.FULL_WIDTH_CAPTION, useUnmergedTree = true)
            .assertDoesNotExist()
    }

    @Test
    fun fullWidthCaptionKeepsTheCaptionColors() {
        render {
            OceanTransactionListReadOnly(
                content = content,
                amount = amount,
                captionLayout = TransactionListCaptionLayout.FullWidth
            )
            OceanTransactionListReadOnly(
                content = content.copy(caption = "Disabled caption"),
                amount = amount,
                state = OceanTransactionListState.Disabled,
                captionLayout = TransactionListCaptionLayout.FullWidth
            )
        }

        assertEquals(Int.MAX_VALUE, layout(code).layoutInput.maxLines)
        assertEquals(Int.MAX_VALUE, layout("Disabled caption").layoutInput.maxLines)
        assertEquals(spacing.darkDown, layout(code).layoutInput.style.color)
        assertEquals(spacing.darkUp, layout("Disabled caption").layoutInput.style.color)
        assertEquals(1, composeTestRule.onAllNodesWithText(code, useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    @Test
    fun loadingIsTheSameAsInline() {
        render {
            Column(Modifier.testTag("inline")) {
                OceanTransactionListReadOnly(
                    content = content,
                    amount = amount,
                    icon = Samples.icon,
                    state = OceanTransactionListState.Loading
                )
            }
            Column(Modifier.testTag("full")) {
                OceanTransactionListReadOnly(
                    content = content,
                    amount = amount,
                    icon = Samples.icon,
                    state = OceanTransactionListState.Loading,
                    captionLayout = TransactionListCaptionLayout.FullWidth
                )
            }
        }

        node(code).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TransactionListTestTags.FULL_WIDTH_CAPTION, useUnmergedTree = true)
            .assertDoesNotExist()
        val inline = composeTestRule.onNodeWithTag("inline").bounds()
        val full = composeTestRule.onNodeWithTag("full").bounds()
        assertDp("same height", inline.bottom - inline.top, full.bottom - full.top)
    }

    @Test
    fun expandableFullWidthAppliesOnlyToTheParentAndTapStillToggles() {
        val changes = mutableListOf<Boolean>()
        render {
            OceanTransactionListExpandable(
                content = content.copy(caption = longCode),
                amount = amount,
                items = listOf(
                    OceanTransactionListChildItem(
                        content = ContentListStyle.Inverted(title = "Child", description = "Child description", caption = "Child $longCode"),
                        amount = amount
                    )
                ),
                captionLayout = TransactionListCaptionLayout.FullWidth,
                onExpandedChange = { changes += it }
            )
        }

        assertWhole(longCode, minLines = 3)
        node(longCode).performClick()
        composeTestRule.waitForIdle()
        assertEquals(listOf(true), changes)

        val child = layout("Child $longCode")
        assertEquals(2, child.layoutInput.maxLines)
        assertEquals(TextOverflow.Ellipsis, child.layoutInput.overflow)
        assertEquals(1, composeTestRule.onAllNodesWithText("Label", useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    @Test
    fun onlyTheFullWidthCaptionIsSelectable() {
        render {
            OceanTransactionListReadOnly(
                content = content,
                amount = amount,
                captionLayout = TransactionListCaptionLayout.FullWidth
            )
            OceanTransactionListReadOnly(
                content = content.copy(title = "Inline", caption = "Inline caption"),
                amount = amount
            )
        }

        fun roots() = composeTestRule.onAllNodes(isRoot()).fetchSemanticsNodes().size
        val before = roots()

        node("Parcela 1 de 3").performTouchInput { longClick() }
        node("Inline caption").performTouchInput { longClick() }
        composeTestRule.waitForIdle()
        assertEquals("title and inline caption are not selectable", before, roots())

        node(code).performTouchInput { longClick() }
        composeTestRule.waitForIdle()
        assertTrue("long press on the caption selects it (selection handles shown)", roots() > before)
    }

    private companion object {
        val ROW_WIDTH = 360.dp
        val TOLERANCE = 1.dp
        const val CONTAINER = "container"
    }
}
