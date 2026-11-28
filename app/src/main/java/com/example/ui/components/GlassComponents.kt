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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

@Composable
fun DarkGlassCard(
  modifier: Modifier = Modifier,
  staggerIndex: Int = 0,
  highlighted: Boolean = false,
  content: @Composable ColumnScope.() -> Unit,
) {
  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(staggerIndex) {
    if (staggerIndex > 0) {
      delay(staggerIndex * 60L)
    }
    visible = true
  }

  val alpha by animateFloatAsState(
    targetValue = if (visible) 1f else 0f,
    animationSpec = tween(durationMillis = 240),
    label = "card_alpha",
  )
  val translateY by animateFloatAsState(
    targetValue = if (visible) 0f else 18f,
    animationSpec = spring(stiffness = 320f, dampingRatio = 0.8f),
    label = "card_translate_y",
  )
  val borderColor by animateColorAsState(
    targetValue = if (highlighted) CardBorderActive else CardBorder,
    animationSpec = tween(durationMillis = 200),
    label = "card_border",
  )

  val shape = RoundedCornerShape(24.dp)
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
        // Inner top specular highlight
        drawLine(
          color = CardTopHighlight,
          start = Offset(24.dp.toPx(), 1.dp.toPx()),
          end = Offset(size.width - 24.dp.toPx(), 1.dp.toPx()),
          strokeWidth = 1.dp.toPx(),
        )
      }
      .padding(18.dp),
    content = content,
  )
}

@Composable
fun GradientShiftButton(
  text: String,
  onClick: () -> Unit,
  enabled: Boolean = true,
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
      .fillMaxWidth()
      .heightIn(min = 50.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .then(
        if (enabled) {
          Modifier.shadow(
            elevation = 12.dp,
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
      .padding(horizontal = 18.dp, vertical = 14.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (leadingIcon != null) {
        leadingIcon()
        Spacer(modifier = Modifier.width(8.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = if (enabled) Color(0xFF040A17) else TextMuted,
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
  modifier: Modifier = Modifier,
) {
  val containerShape = RoundedCornerShape(14.dp)
  val pillShape = RoundedCornerShape(10.dp)
  val selectedIndex = options.indexOf(selectedOption).coerceAtLeast(0)

  BoxWithConstraints(
    modifier = modifier
      .fillMaxWidth()
      .height(48.dp)
      .clip(containerShape)
      .background(CardGlassSubtle)
      .border(1.dp, CardBorder, containerShape)
      .padding(4.dp),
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
            .padding(horizontal = 6.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = labelProvider(option),
            style = MaterialTheme.typography.labelMedium,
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
fun SelectionPill(
  text: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String? = null,
  modifier: Modifier = Modifier,
) {
  val bgColor by animateColorAsState(
    targetValue = if (selected) AccentCyan.copy(alpha = 0.20f) else CardGlassSubtle,
    animationSpec = tween(160),
    label = "pill_bg",
  )
  val borderColor by animateColorAsState(
    targetValue = if (selected) AccentCyan else CardBorder,
    animationSpec = tween(160),
    label = "pill_border",
  )
  val textColor by animateColorAsState(
    targetValue = if (selected) TextPrimary else TextSecondary,
    animationSpec = tween(160),
    label = "pill_text",
  )

  val shape = RoundedCornerShape(50)
  Box(
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .heightIn(min = 44.dp)
      .minimumInteractiveComponentSize()
      .clip(shape)
      .background(bgColor)
      .border(1.dp, borderColor, shape)
      .semantics { this.selected = selected }
      .clickable(
        role = Role.RadioButton,
        onClick = onClick,
      )
      .padding(horizontal = 14.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      fontFamily = JetBrainsMonoFamily,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      fontSize = 13.sp,
      color = textColor,
      maxLines = 1,
    )
  }
}

class ThousandSeparatorVisualTransformation : VisualTransformation {
  override fun filter(text: AnnotatedString): TransformedText {
    val raw = text.text
    if (raw.isEmpty()) {
      return TransformedText(text, OffsetMapping.Identity)
    }

    val n = raw.length
    val formatted = buildString {
      for (i in 0 until n) {
        if (i > 0 && (n - i) % 3 == 0) {
          append('.')
        }
        append(raw[i])
      }
    }

    val offsetMapping = object : OffsetMapping {
      override fun originalToTransformed(offset: Int): Int {
        val clamped = offset.coerceIn(0, n)
        var dots = 0
        for (i in 1..clamped) {
          if (i < n && (n - i) % 3 == 0) {
            dots++
          }
        }
        return (clamped + dots).coerceIn(0, formatted.length)
      }

      override fun transformedToOriginal(offset: Int): Int {
        val clamped = offset.coerceIn(0, formatted.length)
        var digits = 0
        for (i in 0 until clamped) {
          if (formatted[i] != '.') {
            digits++
          }
        }
        return digits.coerceIn(0, n)
      }
    }

    return TransformedText(AnnotatedString(formatted), offsetMapping)
  }
}

@Composable
fun TelemetryNumberInput(
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  prefix: String? = null,
  suffix: String? = null,
  isRupiah: Boolean = false,
  testTag: String? = null,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  val shape = RoundedCornerShape(14.dp)
  val visualTransformation = remember(isRupiah) {
    if (isRupiah) ThousandSeparatorVisualTransformation() else VisualTransformation.None
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 50.dp)
      .clip(shape)
      .background(CardGlassSubtle)
      .border(1.dp, CardBorder, shape)
      .padding(horizontal = 14.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (prefix != null) {
      Text(
        text = prefix,
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = AccentCyan,
      )
      Spacer(modifier = Modifier.width(8.dp))
    }

    Box(
      modifier = Modifier.weight(1f),
      contentAlignment = Alignment.CenterStart,
    ) {
      if (value.isEmpty()) {
        Text(
          text = placeholder,
          fontFamily = JetBrainsMonoFamily,
          fontSize = 16.sp,
          color = TextMuted,
        )
      }
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 16.sp,
          color = TextPrimary,
          fontFeatureSettings = "tnum",
        ),
        cursorBrush = SolidColor(AccentCyan),
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(
          keyboardType = if (isRupiah) KeyboardType.Number else KeyboardType.Decimal,
          imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(
          onDone = { focusManager.clearFocus() },
        ),
        modifier = Modifier
          .fillMaxWidth()
          .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
      )
    }

    if (suffix != null) {
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = suffix,
        style = MaterialTheme.typography.labelLarge,
        color = TextSecondary,
      )
    }

    if (value.isNotEmpty()) {
      Spacer(modifier = Modifier.width(4.dp))
      IconButton(
        onClick = { onValueChange("") },
        modifier = Modifier
          .size(36.dp)
          .minimumInteractiveComponentSize(),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = "Hapus input",
          tint = TextSecondary,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
fun CompactStickyBar(
  visible: Boolean,
  totalText: String,
  bibitText: String,
  canCopy: Boolean,
  onCopyClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = visible,
    enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(tween(180)),
    exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(tween(160)),
    modifier = modifier,
  ) {
    Surface(
      color = CanvasBottom.copy(alpha = 0.96f),
      border = BorderStroke(1.dp, CardBorderActive.copy(alpha = 0.45f)),
      shadowElevation = 8.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "TOTAL HARGA",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            letterSpacing = 0.8.sp,
          )
          Text(
            text = totalText,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = AccentCyan,
          )
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = "BIBIT",
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
            Text(
              text = bibitText,
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 15.sp,
              color = TextPrimary,
            )
          }
          IconButton(
            onClick = onCopyClick,
            enabled = canCopy,
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .background(if (canCopy) AccentCyan.copy(alpha = 0.16f) else CardGlassSubtle)
              .border(1.dp, if (canCopy) AccentCyan.copy(alpha = 0.5f) else CardBorder, CircleShape),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = "Salin Rincian Racikan",
              tint = if (canCopy) AccentCyan else TextMuted,
              modifier = Modifier.size(18.dp),
            )
          }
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
          modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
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
