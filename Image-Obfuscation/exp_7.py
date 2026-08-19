import io
try:
    from google.cloud import vision
except ImportError:
    vision = None

from PIL import Image, ImageFilter

def obfuscate_image(image_path):
    # Authenticate with Google Cloud Vision API
    # Note: You must set the GOOGLE_APPLICATION_CREDENTIALS environment variable
    if vision:
        client = vision.ImageAnnotatorClient()
        
        # Read the image file
        with io.open(image_path, 'rb') as image_file:
            content = image_file.read()
        
        # Create a Vision API image object
        image = vision.Image(content=content)
        
        try:
            # Call Google Cloud Vision API (Safe Search)
            response = client.safe_search_detection(image=image)
            print("Safe search response received.")
        except Exception as e:
            print(f"Vision API Error (skipping to local blur): {e}")
    else:
        print("google-cloud-vision not installed, skipping API call.")
    

    # Apply blurring to obfuscate the image using Pillow (PIL)
    # The Cloud Vision API does not return a blurred image, so we do it locally.
    output_path = 'obfuscated_image.jpg'
    with Image.open(image_path) as img:
        # Blur the image
        blurred_image = img.filter(ImageFilter.GaussianBlur(radius=15))
        # Save the obfuscated image
        blurred_image.save(output_path, 'JPEG')
        
    return output_path

if __name__ == '__main__':
    # Set the path to the image file.
    image_path = 'original_image.jpg'
    
    try:
        # Obfuscate the image
        obfuscated_image_path = obfuscate_image(image_path)
        # Print the path to the obfuscated image
        print('Obfuscated image path:', obfuscated_image_path)
    except Exception as e:
        print(f"Error running obfuscation: {e}")
