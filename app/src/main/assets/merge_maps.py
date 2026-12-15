from PIL import Image

def merge_maps():
    # Open all four images
    top_left = Image.open('Top-Left.png')
    top_right = Image.open('Top-Right.png')
    bottom_left = Image.open('Bottom-Left.png')
    bottom_right = Image.open('Bottom-Right.png')

    # Get dimensions
    width = top_left.width + top_right.width
    height = top_left.height + bottom_left.height

    # Create new image with combined dimensions
    merged_map = Image.new('RGB', (width, height))

    # Paste images in their respective positions
    merged_map.paste(top_left, (0, 0))
    merged_map.paste(top_right, (top_left.width, 0))
    merged_map.paste(bottom_left, (0, top_left.height))
    merged_map.paste(bottom_right, (top_left.width, top_left.height))

    # Save the merged image
    merged_map.save('map.png')

if __name__ == '__main__':
    merge_maps()
