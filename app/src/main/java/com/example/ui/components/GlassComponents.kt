package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.dialog
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AccentCobalt
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentDeepBlue
import com.example.ui.theme.AccentGlow
import com.example.ui.theme.CanvasBottom
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderActive
import com.example.ui.theme.CardGlass
import com.example.ui.theme.CardGlassElevated
import com.example.ui.theme.CardGlassSubtle
import com.example.ui.theme.CardTopHighlight
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SemanticEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

enum class DensityTier {
  XS, // <= 600dp
  S,  // 601..700dp
  M,  // 701..820dp
  L,  // > 820dp
  ;

  val controlHeight: Dp
    get() = when (this) {
      XS -> 28.dp
      S -> 32.dp
      M -> 38.dp
      L -> 42.dp
    }

  val slotHeight: Dp
    get() = when (this) {
      XS -> 28.dp
      S -> 32.dp
      M -> 38.dp
      L -> 42.dp
    }

  val pillHeight: Dp
    get() = when (this) {
      XS -> 22.dp
      S -> 26.dp
      M -> 30.dp
      L -> 33.dp
    }

  val rowGap: Dp
    get() = when (this) {
      XS -> 2.dp
      S -> 3.dp
      M -> 5.dp
      L -> 6.dp
    }

  val cardPadding: Dp
    get() = when (this) {
      XS -> 6.dp
      S -> 8.dp
      M -> 11.dp
      L -> 13.dp
    }
}

fun resolveDensityTier(heightDp: Dp): DensityTier = when {
  heightDp <= 600.dp -> DensityTier.XS
  heightDp <= 700.dp -> DensityTier.S
  heightDp <= 820.dp -> DensityTier.M
  else -> DensityTier.L
}

@Composable
fun ThinDivider(
  tier: DensityTier,
  modifier: Modifier = Modifier,
) {
  if (tier == DensityTier.M || tier == DensityTier.L) {
    Box(
      modifier = modifier
        .fillMaxWidth()
        .height(1.dp)
        .background(com.example.ui.theme.DividerSubtle),
    )
  }
}

@Composable
fun DarkGlassCard(
  modifier: Modifier = Modifier,
  staggerIndex: Int = 0,
  highlighted: Boolean = false,
  contentPadding: PaddingValues = PaddingValues(14.dp),
  content: @Composable ColumnScope.() -> Unit,
) {
  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(staggerIndex) {
    if (staggerIndex > 0) delay(staggerIndex * 60L)
    visible = true
  }

  val alpha by animateFloatAsState(
    targetValue = if (visible) 1f else 0f,
    animationSpec = tween(durationMillis = 220),
    label = "card_alpha",
  )
  val translateY by animateFloatAsState(
    targetValue = if (visible) 0f else 12f,
    animationSpec = spring(stiffness = 320f, dampingRatio = 0.8f),
    label = "card_translate_y",
  )
  val borderColor by animateColorAsState(
    targetValue = if (highlighted) CardBorderActive else CardBorder,
    animationSpec = tween(durationMillis = 200),
    label = "card_border",
  )

  val shape = RoundedCornerShape(20.dp)
  Column(
    modifier = modifier
      .fillMaxWidth()
      .graphicsLayer {
        this.alpha = alpha
        this.translationY = translateY
      }
      .clip(shape)
      .background(CardGlass)
      .border(1.dp, borderColor, shape)
      .drawBehind {
        drawLine(
          color = CardTopHighlight,
          start = Offset(24.dp.toPx(), 1.dp.toPx()),
          end = Offset(size.width - 24.dp.toPx(), 1.dp.toPx()),
          strokeWidth = 1.dp.toPx(),
        )
      }
      .padding(contentPadding),
    content = content,
  )
}

@Composable
fun GradientShiftButton(
  text: String,
  onClick: () -> Unit,
  enabled: Boolean = true,
  height: Dp = 44.dp,
  testTag: String? = null,
  leadingIcon: (@Composable () -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val scale by animateFloatAsState(
    targetValue = if (isPressed && enabled) 0.97f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.7f),
    label = "btn_scale",
  )
  val gradientShift by animateFloatAsState(
    targetValue = if (isPressed) 1f else 0f,
    animationSpec = tween(durationMillis = 500),
    label = "btn_gradient_shift",
  )

  val shape = RoundedCornerShape(14.dp)
  val brush = if (enabled) {
    Brush.linearGradient(
      colors = listOf(AccentCyan, AccentCobalt, AccentDeepBlue),
      start = Offset(-120f + 160f * gradientShift, 0f),
      end = Offset(480f + 220f * gradientShift, 180f),
    )
  } else {
    SolidColor(Color(0xFF1A2744))
  }

  Box(
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .height(height)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .then(
        if (enabled) {
          Modifier.shadow(
            elevation = 8.dp,
            shape = shape,
            ambientColor = AccentGlow,
            spotColor = AccentGlow,
          )
        } else {
          Modifier
        },
      )
      .clip(shape)
      .background(brush)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        enabled = enabled,
        role = Role.Button,
        onClick = onClick,
      )
      .padding(horizontal = 14.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (leadingIcon != null) {
        leadingIcon()
        Spacer(modifier = Modifier.width(6.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = if (enabled) Color(0xFF040A17) else TextMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun GlassOutlineButton(
  text: String,
  onClick: () -> Unit,
  enabled: Boolean = true,
  height: Dp = 44.dp,
  testTag: String? = null,
  leadingIcon: (@Composable () -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed && enabled) 0.97f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.7f),
    label = "outline_btn_scale",
  )

  val shape = RoundedCornerShape(14.dp)
  Box(
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .height(height)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(shape)
      .background(CardGlassSubtle)
      .border(1.dp, if (enabled) CardBorderActive.copy(alpha = 0.6f) else CardBorder, shape)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        enabled = enabled,
        role = Role.Button,
        onClick = onClick,
      )
      .padding(horizontal = 12.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (leadingIcon != null) {
        leadingIcon()
        Spacer(modifier = Modifier.width(6.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (enabled) TextPrimary else TextMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun <T> GlassSegmentedControl(
  options: List<T>,
  selectedOption: T,
  labelProvider: (T) -> String,
  onSelect: (T) -> Unit,
  tagPrefix: String,
  height: Dp = 40.dp,
  modifier: Modifier = Modifier,
) {
  val containerShape = RoundedCornerShape(14.dp)
  val pillShape = RoundedCornerShape(10.dp)
  val selectedIndex = options.indexOf(selectedOption).coerceAtLeast(0)

  BoxWithConstraints(
    modifier = modifier
      .fillMaxWidth()
      .height(height)
      .clip(containerShape)
      .background(CardGlassSubtle)
      .border(1.dp, CardBorder, containerShape)
      .padding(3.dp),
  ) {
    val itemWidth = maxWidth / options.size.coerceAtLeast(1)
    val indicatorOffset by animateDpAsState(
      targetValue = itemWidth * selectedIndex,
      animationSpec = spring(stiffness = 360f, dampingRatio = 0.82f),
      label = "segment_indicator",
    )

    Box(
      modifier = Modifier
        .offset(x = indicatorOffset)
        .width(itemWidth)
        .fillMaxHeight()
        .clip(pillShape)
        .background(
          Brush.linearGradient(
            colors = listOf(
              AccentCyan.copy(alpha = 0.24f),
              AccentCobalt.copy(alpha = 0.30f),
            ),
          ),
        )
        .border(1.dp, AccentCyan.copy(alpha = 0.55f), pillShape),
    )

    Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
      options.forEachIndexed { idx, option ->
        val isSelected = option == selectedOption
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .testTag("${tagPrefix}_$idx")
            .clip(pillShape)
            .semantics { selected = isSelected }
            .clickable(
              role = Role.RadioButton,
              onClick = { onSelect(option) },
            )
            .padding(horizontal = 4.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = labelProvider(option),
            style = MaterialTheme.typography.labelMedium,
            fontSize = if (height <= 34.dp) 11.sp else 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) TextPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
fun CompactPill(
  text: String,
  selected: Boolean,
  enabled: Boolean = true,
  height: Dp = 34.dp,
  onClick: () -> Unit,
  testTag: String? = null,
  modifier: Modifier = Modifier,
) {
  val bgColor by animateColorAsState(
    targetValue = when {
      !enabled -> CardGlassSubtle.copy(alpha = 0.4f)
      selected -> AccentCyan.copy(alpha = 0.22f)
      else -> CardGlassSubtle
    },
    animationSpec = tween(150),
    label = "pill_bg",
  )
  val borderColor by animateColorAsState(
    targetValue = when {
      !enabled -> CardBorder.copy(alpha = 0.4f)
      selected -> AccentCyan
      else -> CardBorder
    },
    animationSpec = tween(150),
    label = "pill_border",
  )

  val shape = RoundedCornerShape(50)
  Box(
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .height(height)
      .alpha(if (enabled) 1f else 0.42f)
      .clip(shape)
      .background(bgColor)
      .border(1.dp, borderColor, shape)
      .semantics { this.selected = selected }
      .clickable(
        enabled = enabled,
        role = Role.RadioButton,
        onClick = onClick,
      )
      .padding(horizontal = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      fontFamily = JetBrainsMonoFamily,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      fontSize = 11.5.sp,
      color = if (selected && enabled) TextPrimary else TextSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
fun InlineManualPill(
  isEditing: Boolean,
  value: String,
  onValueChange: (String) -> Unit,
  onActivate: () -> Unit,
  enabled: Boolean = true,
  isDecimal: Boolean = true,
  placeholder: String = "...",
  height: Dp = 34.dp,
  pillTestTag: String,
  inputTestTag: String,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  val shape = RoundedCornerShape(50)

  if (!isEditing) {
    CompactPill(
      text = "Manual",
      selected = false,
      enabled = enabled,
      height = height,
      onClick = onActivate,
      testTag = pillTestTag,
      modifier = modifier,
    )
  } else {
    Box(
      modifier = modifier
        .height(height)
        .alpha(if (enabled) 1f else 0.42f)
        .clip(shape)
        .background(AccentCyan.copy(alpha = 0.16f))
        .border(1.dp, AccentCyan, shape)
        .padding(horizontal = 6.dp),
      contentAlignment = Alignment.Center,
    ) {
      if (value.isEmpty()) {
        Text(
          text = placeholder,
          fontFamily = JetBrainsMonoFamily,
          fontSize = 14.sp,
          color = TextMuted,
          textAlign = TextAlign.Center,
        )
      }
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = true,
        textStyle = TextStyle(
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = TextPrimary,
          textAlign = TextAlign.Center,
          fontFeatureSettings = "tnum",
        ),
        cursorBrush = SolidColor(AccentCyan),
        keyboardOptions = KeyboardOptions(
          keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number,
          imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        modifier = Modifier
          .fillMaxWidth()
          .testTag(inputTestTag),
      )
    }
  }
}

class ThousandSeparatorVisualTransformation : VisualTransformation {
  override fun filter(text: AnnotatedString): TransformedText {
    val raw = text.text
    if (raw.isEmpty()) return TransformedText(text, OffsetMapping.Identity)

    val n = raw.length
    val formatted = buildString {
      for (i in 0 until n) {
        if (i > 0 && (n - i) % 3 == 0) append('.')
        append(raw[i])
      }
    }

    val offsetMapping = object : OffsetMapping {
      override fun originalToTransformed(offset: Int): Int {
        val clamped = offset.coerceIn(0, n)
        var dots = 0
        for (i in 1..clamped) {
          if (i < n && (n - i) % 3 == 0) dots++
        }
        return (clamped + dots).coerceIn(0, formatted.length)
      }

      override fun transformedToOriginal(offset: Int): Int {
        val clamped = offset.coerceIn(0, formatted.length)
        var digits = 0
        for (i in 0 until clamped) {
          if (formatted[i] != '.') digits++
        }
        return digits.coerceIn(0, n)
      }
    }

    return TransformedText(AnnotatedString(formatted), offsetMapping)
  }
}

@Composable
fun FloatingLabelInput(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  prefix: String? = null,
  suffix: String? = null,
  isRupiah: Boolean = false,
  enabled: Boolean = true,
  height: Dp = 44.dp,
  testTag: String? = null,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  val shape = RoundedCornerShape(14.dp)
  val visualTransformation = remember(isRupiah) {
    if (isRupiah) ThousandSeparatorVisualTransformation() else VisualTransformation.None
  }

  val isCompact = height <= 36.dp
  Box(
    modifier = modifier
      .height(height)
      .alpha(if (enabled) 1f else 0.45f)
      .clip(shape)
      .background(CardGlassSubtle)
      .border(1.dp, CardBorder, shape)
      .padding(horizontal = 8.dp, vertical = if (isCompact) 2.dp else 3.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontSize = if (isCompact) 8.sp else 9.sp,
      lineHeight = if (isCompact) 9.sp else 10.sp,
      color = TextSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.align(Alignment.TopStart),
    )
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.BottomStart),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (prefix != null) {
        Text(
          text = prefix,
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = if (isCompact) 11.sp else 13.sp,
          color = if (enabled) AccentCyan else TextMuted,
        )
        Spacer(modifier = Modifier.width(3.dp))
      }
      Box(
        modifier = Modifier.weight(1f),
        contentAlignment = Alignment.CenterStart,
      ) {
        if (value.isEmpty() && enabled) {
          Text(
            text = placeholder,
            fontFamily = JetBrainsMonoFamily,
            fontSize = if (isCompact) 12.5.sp else 15.sp,
            color = TextMuted,
          )
        }
        BasicTextField(
          value = if (enabled) value else "0",
          onValueChange = onValueChange,
          enabled = enabled,
          singleLine = true,
          textStyle = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (isCompact) 12.5.sp else 16.sp,
            color = if (enabled) TextPrimary else TextSecondary,
            fontFeatureSettings = "tnum",
          ),
          cursorBrush = SolidColor(AccentCyan),
          visualTransformation = visualTransformation,
          keyboardOptions = KeyboardOptions(
            keyboardType = if (isRupiah) KeyboardType.Number else KeyboardType.Decimal,
            imeAction = ImeAction.Done,
          ),
          keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
          modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        )
      }
      if (suffix != null) {
        Spacer(modifier = Modifier.width(3.dp))
        Text(
          text = suffix,
          style = MaterialTheme.typography.labelSmall,
          fontSize = 10.sp,
          color = TextSecondary,
        )
      }
    }
  }
}

@Composable
fun HargaBahanBottomSheet(
  visible: Boolean,
  hargaAbsolutInput: String,
  hargaAlkoholInput: String,
  onHargaAbsolutChange: (String) -> Unit,
  onHargaAlkoholChange: (String) -> Unit,
  onResetDefault: () -> Unit,
  onDismiss: () -> Unit,
) {
  if (!visible) return

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.58f))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        ),
      contentAlignment = Alignment.BottomCenter,
    ) {
      val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .semantics { dialog() }
          .clip(shape)
          .background(CanvasBottom)
          .border(1.dp, CardBorderActive.copy(alpha = 0.55f), shape)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {}, // absorb clicks inside sheet
          )
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = "Harga Bahan Pelarut",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Tidak ikut direset oleh tombol Reset",
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(44.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Tutup",
              tint = TextSecondary,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          FloatingLabelInput(
            label = "Harga Absolut / ml",
            value = hargaAbsolutInput,
            onValueChange = onHargaAbsolutChange,
            placeholder = "700",
            prefix = "Rp",
            isRupiah = true,
            height = 50.dp,
            testTag = "input_harga_absolut",
            modifier = Modifier.weight(1f),
          )
          FloatingLabelInput(
            label = "Harga Alkohol / ml",
            value = hargaAlkoholInput,
            onValueChange = onHargaAlkoholChange,
            placeholder = "0",
            prefix = "Rp",
            isRupiah = true,
            height = 50.dp,
            testTag = "input_harga_alkohol",
            modifier = Modifier.weight(1f),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          TextButton(
            onClick = onResetDefault,
            modifier = Modifier.testTag("reset_harga_bahan_link"),
          ) {
            Text(
              text = "Kembalikan default",
              style = MaterialTheme.typography.labelLarge,
              color = AccentCyan,
            )
          }
          GradientShiftButton(
            text = "Selesai",
            onClick = onDismiss,
            height = 44.dp,
            testTag = "close_harga_bahan_button",
            modifier = Modifier.width(130.dp),
          )
        }
      }
    }
  }
}

@Composable
fun TelemetryToast(
  message: String?,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = message != null,
    enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(tween(180)),
    exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(tween(180)),
    modifier = modifier,
  ) {
    if (message != null) {
      Surface(
        shape = RoundedCornerShape(50),
        color = CardGlassElevated,
        border = BorderStroke(1.dp, SemanticEmerald.copy(alpha = 0.65f)),
        shadowElevation = 10.dp,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = SemanticEmerald,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = message,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
          )
        }
      }
    }
  }
}
