extends Area2D

signal checkpoint_activated(pos: Vector2)

var activated: bool = false
var _time: float = 0.0

func _ready() -> void:
	body_entered.connect(_on_body_entered)

func _process(delta: float) -> void:
	_time += delta
	queue_redraw()

func _on_body_entered(body: Node2D) -> void:
	if activated or not body.is_in_group("player"):
		return
	activated = true
	body.set_checkpoint(global_position + Vector2(0, -64))
	AudioManager.play_checkpoint()
	checkpoint_activated.emit(global_position)

func _draw() -> void:
	draw_rect(Rect2(-4, -78, 8, 78), Color(0.43, 0.30, 0.25))
	draw_circle(Vector2(0, -80), 7.0, Color(1.0, 0.84, 0.31))
	var fy := -74.0 if activated else -40.0
	var wave := sin(_time * 6.0) * 3.0
	var col := Color(0.0, 0.90, 0.46) if activated else Color(0.81, 0.85, 0.86)
	draw_colored_polygon(PackedVector2Array([
		Vector2(4, fy), Vector2(40, fy + 10 + wave), Vector2(4, fy + 24)
	]), col)
