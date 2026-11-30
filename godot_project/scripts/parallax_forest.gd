extends Node2D

@export var sky_top: Color = Color(0.34, 0.80, 0.95)
@export var sky_bottom: Color = Color(0.85, 0.97, 0.82)
@export var tree_color: Color = Color(0.24, 0.64, 0.42)

func _draw() -> void:
	draw_rect(Rect2(-600, -400, 4000, 1600), sky_bottom.lerp(sky_top, 0.45))
	for i in range(18):
		var tx := i * 240.0
		draw_rect(Rect2(tx - 12, 340, 24, 240), Color(0.29, 0.20, 0.15, 0.65))
		draw_circle(Vector2(tx, 330), 65.0, tree_color)
		draw_circle(Vector2(tx - 32, 355), 48.0, tree_color.darkened(0.1))
		draw_circle(Vector2(tx + 32, 355), 48.0, tree_color.darkened(0.1))
