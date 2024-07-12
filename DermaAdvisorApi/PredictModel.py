from ultralytics import YOLO
import cv2
import matplotlib.pyplot as plt

class_names = ['Acne', 'Alopecia', 'Eczema', 'Melasma', 'Psoriasis', 'Ringworm', 'Rosacea', 'Seborrheic Keratoses',
               'Skin Cancer', 'Urticaria Hives', 'Vascular Tumors', 'Warts', 'vitiligo']

image_path = "Data/acne.jpg"
model_path = "best.pt"


async def predict_model(image_path):
    # Load the trained model
    model = YOLO('best.pt')

    # load the image
    image = cv2.imread(image_path)

    # Perform prediction
    results = model(image)
    print('Results ==============', len(results))
    predictions = []
    for result in results:
        boxes = result.boxes  # boxes object containing detected bounding boxes
        print('boxes ==============', len(boxes))
        for box in boxes:
            # Unpack the box attributes
            bbox = box.xyxy[0].cpu().numpy()  # Extract the bounding box coordinates
            confidence = box.conf.cpu().numpy()  # Extract the confidence score
            class_id = box.cls.cpu().numpy()  # Extract the class ID

            xmin, ymin, xmax, ymax = bbox
            class_name = class_names[int(class_id)]

            # Draw bounding box and label
            cv2.rectangle(image, (int(xmin), int(ymin)), (int(xmax), int(ymax)), (0, 255, 0), 2)
            # confidence_score = float(confidence)
            cv2.putText(image, f'{class_name} {float(confidence):.2f}', (int(xmin), int(ymin) - 10),
                        cv2.FONT_HERSHEY_SIMPLEX, 0.9,
                        (36, 255, 12), 2)

            predictions.append({
                'class_name': class_names[int(class_id)],
                'confidence': float(confidence)
            })

    for pred in predictions:
        print(f"Class: {pred['class_name']}, Confidence: {pred['confidence']}")

    if not predictions:
        top_prediction = {
            'class_name': 'Nothing Detected',
            'confidence': 0.0
        }
    else:
        top_prediction = max(predictions, key=lambda x: x['confidence'])

    print('TOP === ',top_prediction)

    # Convert BGR image to RGB
    image_rgb = cv2.cvtColor(image, cv2.COLOR_BGR2RGB)

    disease_class = top_prediction['class_name']
    confidence = str(int(top_prediction['confidence'] * 100)) + '%'

    # plt.figure(figsize=(10, 10))
    # plt.imshow(image_rgb)
    # plt.axis('off')
    # plt.show()
    # print("Class Name", disease_class)
    # print("Confidence Score", confidence)
    return disease_class, confidence


#predict_model(image_path)
# def get_predictions(image_path):
#     # Load the YOLOv8 model
#     model = YOLO('best.pt')
#     # Load the image
#     image = cv2.imread(image_path)
#     if image is None:
#         raise ValueError(f"Image at path {image_path} could not be loaded.")
#
#     # Perform prediction
#     results = model.predict(image)
#
#     # Process results
#     predictions = []
#     for result in results:
#         for box in result.boxes:
#             class_id = int(box.cls[0])  # Class id
#             confidence = float(box.conf[0])  # Confidence score
#             bbox = box.xyxy[0].tolist()  # Bounding box coordinates (x1, y1, x2, y2)
#
#             predictions.append({
#                 'class_name': class_names[class_id],
#                 'confidence': confidence,
#                 'bbox': bbox
#             })
#     print(len(predictions))
#     return predictions
#
#
# predictions = get_predictions(image_path)
# # Print predictions
# for pred in predictions:
#     print(f"Class: {pred['class_name']}, Confidence: {pred['confidence']}, BBox: {pred['bbox']}")
