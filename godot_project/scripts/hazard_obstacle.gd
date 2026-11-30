extends Area2D

@export var is_pit_water: bool = false
@export var box_size: Vector2 = Vector2(48, 28)

func _ready() -> void:
	body_entered.connect(_on_body_entered)

func _on_body_entered(body: Node2D) -> void:
	if body.is_in_group("player"):
		body.apply_damage(global_position, is_pit_water)

func _draw() -> void:
	if is_pit_water:
		draw_rect(Rect2(-box_size.x * 0.5, -box_size.y * 0.5, box_size.x, box_size.y), Color(0.16, 0.71, 0.96, 0.82))
	else:
		draw_circle(Vector2(-10, 0), 14.0, Color(0.11, 0.37, 0.13))
		draw_circle(Vector2(0, -4), 16.0, Color(0.18, 0.49, 0.20))
		draw_circle(Vector2(10, 0), 14.0, Color(0.11, 0.37, 0.13))
		draw_circle(Vector2(-6, -4), 4.0, Color(1.0, 0.32, 0.32))
		draw_circle(Vector2(7, -2), 4.0, Color(1.0, 0.32, 0.32))
