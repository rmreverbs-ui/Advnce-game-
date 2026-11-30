extends Area2D

signal level_completed

var _time: float = 0.0
var _triggered: bool = false

func _ready() -> void:
	body_entered.connect(_on_body_entered)

func _process(delta: float) -> void:
	_time += delta
	queue_redraw()

func _on_body_entered(body: Node2D) -> void:
	if _triggered or not body.is_in_group("player"):
		return
	_triggered = true
	AudioManager.play_victory()
	level_completed.emit()

func _draw() -> void:
	var pulse := 1.0 + 0.08 * sin(_time * 4.0)
	draw_circle(Vector2(0, -48), 52.0 * pulse, Color(0.41, 0.94, 0.68, 0.25))
	draw_rect(Rect2(-40, -90, 80, 90), Color(0.36, 0.25, 0.22))
	draw_rect(Rect2(-28, -78, 56, 78), Color(0.0, 0.85, 0.68))
	draw_circle(Vector2(0, -42), 20.0 * pulse, Color(1.0, 0.96, 0.68, 0.7))
