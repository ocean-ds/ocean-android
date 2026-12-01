package br.com.useblu.oceands.components.compose

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.useblu.oceands.model.OceanBadgeType
import br.com.useblu.oceands.model.OceanTagType
import br.com.useblu.oceands.ui.compose.OceanBorderRadius
import br.com.useblu.oceands.ui.compose.OceanBorderWidth
import br.com.useblu.oceands.ui.compose.OceanColors
import br.com.useblu.oceands.ui.compose.OceanSpacing
import br.com.useblu.oceands.ui.compose.OceanTextStyle
import br.com.useblu.oceands.utils.OceanIcons

@Preview
@Composable
fun OceanShortcutPreview() {
    val models = listOf(
        OceanShortcutModel(
            label = "TinyVertical",
            icon = OceanIcons.ACADEMIC_CAP_SOLID,
            action = {},
            tag = OceanShortcutTag("Novo", OceanTagType.Important)
        ),
        OceanShortcutModel(
            label = "TinyVertical",
            icon = OceanIcons.ACADEMIC_CAP_SOLID,
            badge = OceanShortcutBadge(count = 120, type = OceanBadgeType.WARNING)
        ),

        OceanShortcutModel(
            label = "TinyHorizontal",
            icon = OceanIcons.ACADEMIC_CAP_SOLID,
            layout = OceanShortcutLayout.TinyHorizontal
        ),
        OceanShortcutModel(
            label = "TinyHorizontal",
            icon = OceanIcons.ACADEMIC_CAP_SOLID,
            layout = OceanShortcutLayout.TinyHorizontal,
            tag = OceanShortcutTag(
                text = "A 21x",
                type = OceanTagType.Highlight,
                position = OceanShortcutTag.Position.Center
            )
        ),

        OceanShortcutModel(
            label = "TinyVertical Blocked",
            icon = OceanIcons.ACADEMIC_CAP_SOLID,
            blocked = true
        ),
        OceanShortcutModel(
            label = "TinyHor Blocked",
            icon = OceanIcons.ACADEMIC_CAP_SOLID,
            blocked = true,
            layout = OceanShortcutLayout.TinyHorizontal
        ),

        OceanShortcutModel(
            label = "pTwo lines Small test eqeqww",
            icon = OceanIcons.ACADEMIC_CAP_SOLID,
            layout = OceanShortcutLayout.Small,
            badge = OceanShortcutBadge(count = 120, type = OceanBadgeType.WARNING)
        ),
        OceanShortcutModel(
            label = "Small",
            icon = OceanIcons.ACADEMIC_CAP_SOLID,
            layout = OceanShortcutLayout.Small,
            tag = OceanShortcutTag("Novo", OceanTagType.Highlight)
        ),

        OceanShortcutModel(
            label = "Small",
            icon = OceanIcons.ACADEMIC_CAP_SOLID,
            layout = OceanShortcutLayout.Small
        ),
        OceanShortcutModel(
            label = "MediumHorizontal",
            icon = OceanIcons.ACADEMIC_CAP_SOLID,
            layout = OceanShortcutLayout.MediumHorizontal,
            description = "Lorem ipsum dolor sit amet, consectetur."
        ),

        OceanShortcutModel(
            label = "MediumVertical Disabled",
            icon = OceanIcons.ACADEMIC_CAP_SOLID,
            layout = OceanShortcutLayout.MediumVertical,
            description = "Lorem ipsum dolor sit amet, consectetur.",
            disabled = true
        ),
        OceanShortcutModel(
            label = "MediumVertical Disabled",
            icon = OceanIcons.ACADEMIC_CAP_SOLID,
            layout = OceanShortcutLayout.MediumVertical,
            description = "Lorem ipsum dolor sit amet, consectetur.",
            disabled = true
        ),

        OceanShortcutModel(
            label = "Medium Vertical No Descr",
            icon = OceanIcons.ACADEMIC_CAP_SOLID,
            layout = OceanShortcutLayout.MediumVertical,
            description = ""
        ),
        OceanShortcutModel(
            label = "MdVer No Descr",
            icon = OceanIcons.ACADEMIC_CAP_SOLID,
            layout = OceanShortcutLayout.MediumVertical,
            description = ""
        )
    )

    OceanShortcutList(
        models = models,
        columns = 2
    )
}

@Composable
fun OceanShortcutList(
    models: List<OceanShortcutModel>,
    columns: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(OceanSpacing.xxs)
    ) {
        for (i in models.indices step columns) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(OceanSpacing.xxs),
                modifier = Modifier.height(IntrinsicSize.Min)
            ) {
                for (j in 0 until columns) {
                    if (i + j < models.size) {
                        OceanShortcut(
                            model = models[i + j],
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun OceanShortcut(
    model: OceanShortcutModel,
    modifier: Modifier = Modifier
) {
    OceanShortcut(
        label = model.label,
        icon = model.icon,
        modifier = modifier,
        description = model.description,
        badge = model.badge,
        tag = model.tag,
        action = model.action,
        layout = model.layout,
        blocked = model.blocked,
        disabled = model.disabled,
        forceEnableActionWhenBlocked = model.forceEnableActionWhenBlocked,
        customIcon = model.customIcon,
        labelMaxLines = model.labelMaxLines,
        descriptionMaxLines = model.descriptionMaxLines
    )
}

data class OceanShortcutBadge(
    val count: Int,
    val type: OceanBadgeType
)

data class OceanShortcutTag(
    val text: String,
    val type: OceanTagType,
    val position: Position = Position.Top
) {
    enum class Position {
        Top,
        Center;

        @Composable
        fun getModifier(boxScope: BoxScope): Modifier {
            return when (this) {
                Top -> with(boxScope) {
                    Modifier
                        .padding(top = OceanSpacing.xxs, end = OceanSpacing.xxs)
                        .align(Alignment.TopEnd)
                }

                Center -> with(boxScope) {
                    Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = OceanSpacing.xxs)
                }
            }
        }
    }
}

@Composable
fun OceanShortcut(
    label: String,
    icon: OceanIcons,
    modifier: Modifier = Modifier,
    description: String = "",
    badge: OceanShortcutBadge? = null,
    tag: OceanShortcutTag? = null,
    action: (() -> Unit)? = null,
    layout: OceanShortcutLayout = OceanShortcutLayout.TinyVertical,
    blocked: Boolean = false,
    disabled: Boolean = false,
    forceEnableActionWhenBlocked: Boolean = false,
    customIcon: (@Composable () -> Unit)? = null,
    labelMaxLines: Int = Int.MAX_VALUE,
    descriptionMaxLines: Int = Int.MAX_VALUE
) {
    val backgroundColor = if (disabled) {
        OceanColors.interfaceLightDown
    } else OceanColors.interfaceLightPure

    val iconColor = if (disabled) {
        OceanColors.interfaceDarkUp
    } else OceanColors.brandPrimaryDown

    val titleColor = if (disabled) {
        OceanColors.interfaceDarkUp
    } else OceanColors.interfaceDarkDeep

    val borderColor = if (disabled) {
        OceanColors.interfaceLightDown
    } else OceanColors.interfaceLightDown

    Card(
        modifier = modifier.fillMaxHeight(),
        shape = OceanBorderRadius.SM.allCorners.shape(),
        border = BorderStroke(
            width = OceanBorderWidth.Hairline.value,
            color = borderColor
        ),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor,
            disabledContainerColor = backgroundColor
        ),
        // `blocked` desenha o cadeado e, por retrocompatibilidade, segue sem clique.
        // `forceEnableActionWhenBlocked` (default false) libera o clique no item restrito —
        // é o caso em que o clique é o que abre a explicação do motivo. `disabled` é o
        // estado inerte e não tem opt-in: continua sem clique em qualquer combinação.
        enabled = !disabled && action != null && (!blocked || forceEnableActionWhenBlocked),
        onClick = {
            action?.invoke()
        }
    ) {
        Box {
            if (blocked) {
                OceanIcon(
                    iconType = OceanIcons.LOCK_CLOSED_SOLID,
                    modifier = Modifier
                        .padding(top = OceanSpacing.xxs, end = OceanSpacing.xxs)
                        .size(16.dp)
                        .align(Alignment.TopEnd),
                    tint = OceanColors.interfaceDarkUp
                )
            }

            // O canto de cima é do cadeado quando a função está restrita: ele explica o
            // estado do item, e oferta ou contagem não servem para nada se a função não
            // abre. Mesma precedência do Ocean web, onde `blocked` suprime tag e badge.
            // A tag centralizada não divide slot com o cadeado, então continua aparecendo.
            when {
                tag != null && !(blocked && tag.position == OceanShortcutTag.Position.Top) -> {
                    OceanTag(
                        style = OceanTagStyle.Default(
                            label = tag.text,
                            type = tag.type,
                            layout = OceanTagLayout.Small()
                        ),
                        modifier = tag.position.getModifier(this)
                    )
                }

                badge != null && !blocked -> {
                    Box(
                        modifier = Modifier
                            .padding(top = OceanSpacing.xxs, end = OceanSpacing.xxs)
                            .align(Alignment.TopEnd)
                    ) {
                        OceanBadge(
                            text = badge.count.toString(),
                            type = badge.type,
                            size = OceanBadgeSize.Small
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .padding(OceanSpacing.xs)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                layout.GetTextIconLayout {
                    // `customIcon` (default null) ocupa o lugar do ícone do catálogo com o mesmo
                    // tamanho — é o slot para um avatar de iniciais, por exemplo. Com null, nada
                    // muda para quem já usa o componente: `icon` segue desenhado pelo OceanIcon.
                    if (customIcon != null) {
                        Box(modifier = Modifier.size(24.dp)) {
                            customIcon()
                        }
                    } else {
                        OceanIcon(
                            iconType = icon,
                            tint = iconColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    layout.GetSpacer()

                    Box(
                        modifier = layout.getLabelModifier()
                    ) {
                        OceanText(
                            modifier = Modifier.align(Alignment.BottomStart),
                            text = label,
                            style = OceanTextStyle.heading5,
                            color = titleColor,
                            maxLines = labelMaxLines,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (layout.canShowDescription() && description.isNotBlank()) {
                    val descriptionColor = if (disabled) {
                        OceanColors.interfaceDarkUp
                    } else OceanColors.interfaceDarkDown

                    OceanSpacing.StackXXS()

                    OceanText(
                        text = description,
                        style = OceanTextStyle.caption,
                        color = descriptionColor,
                        maxLines = descriptionMaxLines,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Immutable
enum class OceanShortcutLayout {
    TinyVertical,
    TinyHorizontal,
    Small,
    MediumVertical,
    MediumHorizontal;

    @Composable
    internal fun GetSpacer() {
        when (this) {
            TinyVertical,
            TinyHorizontal,
            Small -> OceanSpacing.StackXXS()

            MediumVertical -> OceanSpacing.StackXS()
            MediumHorizontal -> OceanSpacing.StackXXS()
        }
    }

    @Composable
    internal fun GetTextIconLayout(content: @Composable () -> Unit) {
        when (this) {
            TinyVertical,
            Small,
            MediumVertical -> {
                Column {
                    content()
                }
            }

            TinyHorizontal,
            MediumHorizontal -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    content()
                }
            }
        }
    }

    @Composable
    internal fun getLabelModifier(): Modifier {
        return when (this) {
            TinyVertical,
            MediumVertical,
            TinyHorizontal,
            MediumHorizontal -> Modifier
            Small ->
                Modifier
                    .height(
                        height = (OceanTextStyle.heading5.fontSize.value * 2).dp +
                            OceanSpacing.xxs.value.dp
                    )
        }
    }

    fun canShowDescription() = this == MediumHorizontal || this == MediumVertical
}

data class OceanShortcutModel(
    val label: String,
    val description: String = "",
    val icon: OceanIcons,
    val badge: OceanShortcutBadge? = null,
    val tag: OceanShortcutTag? = null,
    val action: (() -> Unit)? = null,
    val layout: OceanShortcutLayout = OceanShortcutLayout.TinyVertical,
    val blocked: Boolean = false,
    val disabled: Boolean = false,
    /**
     * Deixa o item clicável mesmo com [blocked]. Nasce `false`, então nada muda para quem já usa o
     * componente. Ligue quando o clique for a resposta ao cadeado — um item que avisa que a função
     * está restrita e não deixa o cliente descobrir por quê é um beco sem saída.
     */
    val forceEnableActionWhenBlocked: Boolean = false,
    /**
     * Conteúdo Compose desenhado no lugar de [icon], no mesmo quadro de 24dp — slot para um avatar
     * de iniciais, por exemplo. Nasce `null`: [icon] continua sendo o desenho padrão.
     */
    val customIcon: (@Composable () -> Unit)? = null,
    /**
     * Limite de linhas do rótulo e da descrição, com reticências ao estourar. Nascem sem limite
     * (`Int.MAX_VALUE`, o comportamento de hoje); use `1` para cards de altura fixa, como o
     * `Shortcut` do Ocean web faz.
     */
    val labelMaxLines: Int = Int.MAX_VALUE,
    val descriptionMaxLines: Int = Int.MAX_VALUE
)
