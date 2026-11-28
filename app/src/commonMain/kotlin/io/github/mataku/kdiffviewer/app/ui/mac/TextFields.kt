package io.github.mataku.kdiffviewer.app.ui.mac

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mataku.kdiffviewer.app.ui.DiffColors
import io.github.mataku.kdiffviewer.app.ui.KdvIcons
import io.github.mataku.kdiffviewer.app.ui.LocalDiffColors
import io.github.mataku.kdiffviewer.app.ui.LocalKeyboardShortcuts
import io.github.mataku.kdiffviewer.app.ui.keepScrollJumps

@Composable
fun MacTextField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  containerModifier: Modifier = Modifier,
  placeholder: String? = null,
) {
  val colors = LocalDiffColors.current
  var focused by remember { mutableStateOf(false) }
  Box(
    modifier = containerModifier
      .fieldChrome(colors, focused, capsule = false)
      .padding(horizontal = 8.dp, vertical = 4.dp),
    contentAlignment = Alignment.CenterStart,
  ) {
    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      singleLine = true,
      textStyle = TextStyle(color = colors.text, fontSize = 13.sp),
      cursorBrush = SolidColor(colors.text),
      modifier = modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }.keepScrollJumps(LocalKeyboardShortcuts.current),
      decorationBox = { innerTextField ->
        Box(contentAlignment = Alignment.CenterStart) {
          if (value.isEmpty() && placeholder != null) {
            BasicText(text = placeholder, maxLines = 1, style = TextStyle(color = colors.mutedText, fontSize = 13.sp))
          }
          innerTextField()
        }
      },
    )
  }
}

// Looks like an empty MacTextField but only reports clicks, for a field that opens a larger editor in its place.
@Composable
fun MacPlaceholderField(placeholder: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
  val colors = LocalDiffColors.current
  Box(
    modifier = modifier
      .fieldChrome(colors, focused = false, capsule = false)
      .focusProperties { canFocus = false }
      .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = onClick)
      .padding(horizontal = 8.dp, vertical = 4.dp),
    contentAlignment = Alignment.CenterStart,
  ) {
    BasicText(text = placeholder, maxLines = 1, style = TextStyle(color = colors.mutedText, fontSize = 13.sp))
  }
}

@Composable
fun MacSearchField(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  containerModifier: Modifier = Modifier,
  placeholder: String? = null,
) {
  SearchFieldFrame(value.isEmpty(), { onValueChange("") }, modifier, containerModifier, placeholder) { fieldModifier, textStyle, decorationBox ->
    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      singleLine = true,
      textStyle = textStyle,
      cursorBrush = SolidColor(textStyle.color),
      modifier = fieldModifier,
      decorationBox = decorationBox,
    )
  }
}

@Composable
fun MacSearchField(
  value: TextFieldValue,
  onValueChange: (TextFieldValue) -> Unit,
  modifier: Modifier = Modifier,
  containerModifier: Modifier = Modifier,
  placeholder: String? = null,
  trailing: (@Composable () -> Unit)? = null,
) {
  SearchFieldFrame(value.text.isEmpty(), { onValueChange(TextFieldValue()) }, modifier, containerModifier, placeholder, trailing) { fieldModifier, textStyle, decorationBox ->
    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      singleLine = true,
      textStyle = textStyle,
      cursorBrush = SolidColor(textStyle.color),
      modifier = fieldModifier,
      decorationBox = decorationBox,
    )
  }
}

@Composable
private fun SearchFieldFrame(
  empty: Boolean,
  onClear: () -> Unit,
  modifier: Modifier,
  containerModifier: Modifier,
  placeholder: String?,
  trailing: (@Composable () -> Unit)? = null,
  field: @Composable (modifier: Modifier, textStyle: TextStyle, decorationBox: @Composable (innerTextField: @Composable () -> Unit) -> Unit) -> Unit,
) {
  val colors = LocalDiffColors.current
  var focused by remember { mutableStateOf(false) }
  val textStyle = remember(colors) { TextStyle(color = colors.text, fontSize = 13.sp) }
  val placeholderStyle = remember(colors) { TextStyle(color = colors.mutedText, fontSize = 13.sp) }
  val clearInteractionSource = remember { MutableInteractionSource() }
  Row(
    modifier = containerModifier
      .fieldChrome(colors, focused, capsule = true)
      .padding(horizontal = 8.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Image(
      imageVector = KdvIcons.Search,
      contentDescription = null,
      modifier = Modifier.padding(end = 4.dp).size(12.dp),
      colorFilter = ColorFilter.tint(colors.mutedText),
    )
    field(
      Modifier
        .weight(1f)
        .onPreviewKeyEvent { event ->
          if (event.type == KeyEventType.KeyDown && event.key == Key.Escape && !empty) {
            onClear()
            true
          } else {
            false
          }
        }
        .then(modifier)
        .onFocusChanged { focused = it.isFocused }
        .keepScrollJumps(LocalKeyboardShortcuts.current),
      textStyle,
    ) { innerTextField ->
      Box(contentAlignment = Alignment.CenterStart) {
        if (empty && placeholder != null) {
          BasicText(text = placeholder, maxLines = 1, style = placeholderStyle)
        }
        innerTextField()
      }
    }
    trailing?.invoke()
    if (!empty) {
      Image(
        imageVector = KdvIcons.XCircle,
        contentDescription = "Clear",
        modifier = Modifier
          .testTag("search-clear")
          .focusProperties { canFocus = false }
          .clickable(indication = null, interactionSource = clearInteractionSource, role = Role.Button, onClick = onClear)
          .padding(2.dp)
          .size(12.dp),
        colorFilter = ColorFilter.tint(colors.mutedText),
      )
    }
  }
}

@Composable
fun MacTextArea(
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  minLines: Int = 3,
) {
  val colors = LocalDiffColors.current
  var focused by remember { mutableStateOf(false) }
  val textStyle = remember(colors) { TextStyle(color = colors.text, fontSize = 13.sp) }
  Box(
    modifier = Modifier
      .fieldChrome(colors, focused, capsule = false)
      .padding(horizontal = 8.dp, vertical = 6.dp),
  ) {
    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      minLines = minLines,
      textStyle = textStyle,
      cursorBrush = SolidColor(colors.text),
      modifier = modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }.keepScrollJumps(LocalKeyboardShortcuts.current),
    )
  }
}

@Composable
fun MacInlineError(
  text: String,
  modifier: Modifier = Modifier,
) {
  val colors = LocalDiffColors.current
  Row(
    modifier = modifier.semantics(mergeDescendants = true) {},
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Image(
      imageVector = KdvIcons.XCircle,
      contentDescription = null,
      modifier = Modifier.size(12.dp),
      colorFilter = ColorFilter.tint(colors.removedText),
    )
    BasicText(
      text = text,
      style = TextStyle(color = colors.removedText, fontSize = 12.sp),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

private val CapsuleShape = RoundedCornerShape(50)

internal fun Modifier.fieldChrome(colors: DiffColors, focused: Boolean, capsule: Boolean): Modifier {
  val shape = if (capsule) CapsuleShape else ControlShape
  val ringColor = colors.accent.copy(alpha = 0.5f)
  return drawBehind {
    if (focused) {
      val ring = 3.dp.toPx()
      val corner = if (capsule) size.height / 2 else 6.dp.toPx()
      drawGlow(colors.accentGlow, corner, spread = ring)
      drawRoundRect(
        color = ringColor,
        topLeft = Offset(-ring / 2, -ring / 2),
        size = Size(size.width + ring, size.height + ring),
        cornerRadius = CornerRadius(corner + ring / 2),
        style = Stroke(ring),
      )
    }
  }
    .background(colors.background, shape)
    .border(0.5.dp, if (focused) colors.accent else colors.border, shape)
}
