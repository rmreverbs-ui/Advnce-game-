extends Area2D

signal collected(is_star: bool)

@export var is_star: bool = false

var _phase: float = 0.0
var _picked: bool = false

func _ready() -> void:
	body_entered.connect(_on_body_entered)

func _process(delta: float) -> void:
	_phase += delta * 3.6
	queue_redraw()

func _on_body_entered(body: Node2D) -> void:
	if _picked or not body.is_in_group("player"):
		return
	_picked = true
	if is_star:
		AudioManager.play_star()
	else:
		AudioManager.play_coin()
	collected.emit(is_star)
	queue_free()

func _draw() -> void:
	var bob := sin(_phase) * 4.0
	if not is_star:
		var spin := 0.35 + 0.65 * absf(cos(_phase * 0.8))
		draw_set_transform(Vector2(0, bob), 0.0, Vector2(spin, 1.0))
		draw_circle(Vector2.ZERO, 15.0, Color(1.0, 0.70, 0.0))
		draw_circle(Vector2.ZERO, 11.0, Color(1.0, 0.88, 0.51))
		draw_set_transform(Vector2.ZERO, 0.0, Vector2.ONE)
	else:
		var pts := PackedVector2Array()
		for i in range(10):
			var angle := -PI * 0.5 + i * PI / 5.0
			var r := 20.0 if i % 2 == 0 else 9.0
			pts.append(Vector2(cos(angle) * r, sin(angle) * r + bob))
		draw_circle(Vector2(0, bob), 24.0, Color(1.0, 0.95, 0.45, 0.25))
		draw_colored_polygon(pts, Color(1.0, 0.78, 0.1))
