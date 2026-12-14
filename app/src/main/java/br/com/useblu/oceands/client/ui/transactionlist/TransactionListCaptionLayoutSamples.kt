package br.com.useblu.oceands.client.ui.transactionlist

import androidx.compose.runtime.Composable
import br.com.useblu.oceands.components.compose.AmountType
import br.com.useblu.oceands.components.compose.ContentListStyle
import br.com.useblu.oceands.components.compose.list.OceanTransactionListExpandable
import br.com.useblu.oceands.components.compose.transactionlist.OceanTransactionListChildItem
import br.com.useblu.oceands.components.compose.transactionlist.OceanTransactionListReadOnly
import br.com.useblu.oceands.components.compose.transactionlist.OceanTransactionListState
import br.com.useblu.oceands.components.compose.transactionlist.TransactionListCaptionLayout
import br.com.useblu.oceands.components.compose.transactionlist.TransactionListDensity

/**
 * `captionLayout` (MR-1138, Figma `Caption=Full width`): the caption goes to a row of its own,
 * whole, wrapping and selectable (long press to copy); the end side shows only the value. The
 * caption is a 36-character code, as in the installments drawer.
 */
@Composable
internal fun TransactionListCaptionLayoutSamples() {
    val content = ContentListStyle.Inverted(
        title = "Parcela 1 de 3",
        description = "Vence em 15/01/2027",
        caption = UR_CODE
    )
    // Tag and additional data are passed on purpose: FullWidth does not draw them.
    val amount = TransactionListSamples.amount(amount = "R$ 1.314,28")
    val fullWidth = TransactionListCaptionLayout.FullWidth

    SampleSection("captionLayout: Inline (padrão)")
    OceanTransactionListReadOnly(content = content, amount = amount, icon = TransactionListSamples.icon)

    SampleSection("captionLayout: FullWidth · sem ícone")
    OceanTransactionListReadOnly(content = content, amount = amount, captionLayout = fullWidth)

    SampleSection("captionLayout: FullWidth · com ícone")
    OceanTransactionListReadOnly(
        content = content,
        amount = amount,
        icon = TransactionListSamples.icon,
        captionLayout = fullWidth
    )

    SampleSection("captionLayout: FullWidth · density: Compact")
    OceanTransactionListReadOnly(
        content = content,
        amount = amount,
        icon = TransactionListSamples.icon,
        density = TransactionListDensity.Compact,
        captionLayout = fullWidth
    )

    SampleSection("captionLayout: FullWidth · state: Disabled")
    OceanTransactionListReadOnly(
        content = content,
        amount = amount,
        icon = TransactionListSamples.icon,
        state = OceanTransactionListState.Disabled,
        captionLayout = fullWidth
    )

    SampleSection("captionLayout: FullWidth · amount type: Positive")
    OceanTransactionListReadOnly(
        content = content,
        amount = amount.copy(type = AmountType.Positive),
        icon = TransactionListSamples.icon,
        captionLayout = fullWidth
    )

    SampleSection("captionLayout: FullWidth · state: Loading")
    OceanTransactionListReadOnly(
        content = content,
        amount = amount,
        icon = TransactionListSamples.icon,
        state = OceanTransactionListState.Loading,
        captionLayout = fullWidth
    )

    val children = List(2) {
        OceanTransactionListChildItem(
            content = TransactionListSamples.content(),
            amount = TransactionListSamples.amount(),
            icon = TransactionListSamples.childIcon
        )
    }

    SampleSection("Expandable · captionLayout: FullWidth · fechado")
    OceanTransactionListExpandable(
        content = content,
        amount = amount,
        icon = TransactionListSamples.icon,
        items = children,
        footerText = "Additional information",
        captionLayout = fullWidth
    )

    SampleSection("Expandable · captionLayout: FullWidth · aberto")
    OceanTransactionListExpandable(
        content = content,
        amount = amount,
        icon = TransactionListSamples.icon,
        items = children,
        footerText = "Additional information",
        startExpanded = true,
        captionLayout = fullWidth
    )
}

private const val UR_CODE = "a3f1c9e2-7b4d-4e8a-9c21-5d6f0b8e1a27"
